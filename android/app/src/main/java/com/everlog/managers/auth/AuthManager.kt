package com.everlog.managers.auth

import com.everlog.application.EverlogApplication
import android.app.Activity
import android.content.Intent
import android.text.TextUtils
import com.everlog.BuildConfig
import com.everlog.R
import com.everlog.android.auth.data.AuthActionListener
import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.common.kotlin.AppContext
import com.everlog.android.common.persistence.PreferencesManager
import com.everlog.constants.AppRequestCodes
import com.everlog.constants.AppConstants
import com.everlog.data.datastores.AppDatastore
import com.everlog.android.common.data.store.OnStoreItemListener
import com.everlog.data.sync.AppDataSync
import com.everlog.utils.device.DeviceUtils
import com.everlog.managers.apprate.AppLaunchManager
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.SetOptions
import timber.log.Timber

object AuthManager : PreferencesManager() {

    // How the user signed in or registered, as analytics logs it
    private const val LOGIN_METHOD_GUEST = "guest"
    private const val LOGIN_METHOD_EMAIL = "email"
    private const val LOGIN_METHOD_GOOGLE = "google"

    private val TAG = "AuthManager"

    private var mAuth: FirebaseAuth? = null
    private var mClient: GoogleSignInClient? = null
    private var mAuthListener: AuthActionListener? = null

    init {
        setupGoogleClient()
    }

    fun initialize(listener: AuthActionListener) {
        when {
            isLoggedIn -> {
                val uid = mAuth!!.currentUser!!.uid
                val saved = savedUserFor(uid, EverlogApplication.graph.userSession.user())
                if (saved != null) {
                    Timber.tag(TAG).i("Initializing with the saved user")
                    // The store updates the saved user when the document arrives
                    AppDatastore.userStore().getItem(uid, object : OnStoreItemListener<UserDto> {
                        override fun onItemLoaded(item: UserDto, fromCache: Boolean) = Unit

                        override fun onItemLoadingError(throwable: Throwable) {
                            Timber.tag(TAG).w("Couldn't refresh the saved user: %s", throwable.message)
                        }
                    })
                    listener.onSuccess(saved)
                    return
                }
                Timber.tag(TAG).i("Initializing with logged in user")
                // Initialize the user session with the latest local account
                AppDatastore.userStore().getItem(uid, object : OnStoreItemListener<UserDto> {
                    override fun onItemLoaded(item: UserDto, fromCache: Boolean) {
                        listener.onSuccess(item)
                    }

                    override fun onItemLoadingError(throwable: Throwable) {
                        handleAuthError(throwable, object : AuthActionListener() {
                            override fun onError(throwable: Throwable) {
                                logout(listener)
                            }
                        })
                    }
                })
            }
            EverlogApplication.graph.realUserSettings.loggedIn() -> {
                handleAuthError(Exception("User previously logged in but not anymore => logging out"), object : AuthActionListener() {
                    override fun onError(throwable: Throwable) {
                        logout(listener)
                    }
                })
            }
            else -> {
                Timber.tag(TAG).i("Initializing with logged out user")
                listener.onLogout()
            }
        }
    }

    // Login management

    fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?): Boolean {
        if (requestCode == AppRequestCodes.REQUEST_LOGIN_GOOGLE) {
            handleGoogleLoginResult(data)
            return true
        }
        return false
    }

    val isLoggedIn: Boolean
        get() = EverlogApplication.graph.realUserSettings.loggedIn() && mAuth?.currentUser != null

    // Test Lab runs are redirected to this account on login
    val isFirebaseTestLabAccount: Boolean
        get() = mAuth?.currentUser?.email == AppConstants.FIREBASE_TEST_LAB_EMAIL

    fun login(email: String,
              password: String,
              listener: AuthActionListener) {
        var fEmail = email
        var fPassword = password
        mAuthListener = listener
        if (DeviceUtils.isFirebaseTestLabRun()) {
            Timber.tag(TAG).i("Redirecting Firebase Test Lab anonymous login to email login")
            // Force Firebase Test Lab session to use pre-existing account
            fEmail = AppConstants.FIREBASE_TEST_LAB_EMAIL
            fPassword = AppConstants.FIREBASE_TEST_LAB_PASSWORD
        } else {
            Timber.tag(TAG).i("Logging in using email")
        }
        mAuth
                ?.signInWithEmailAndPassword(fEmail, fPassword)
                ?.addOnCompleteListener(getLoginHandler(LOGIN_METHOD_EMAIL))
    }

    fun loginAnonymously(listener: AuthActionListener) {
        if (DeviceUtils.isFirebaseTestLabRun()) {
            // Force Firebase Test Lab session to use pre-existing account
            Timber.tag(TAG).i("Redirecting Firebase Test Lab anonymous login to email login")
            login(AppConstants.FIREBASE_TEST_LAB_EMAIL, AppConstants.FIREBASE_TEST_LAB_PASSWORD, listener)
        } else {
            Timber.tag(TAG).i("Logging in anonymously")
            mAuthListener = listener
            mAuth
                    ?.signInAnonymously()
                    ?.addOnCompleteListener(getLoginHandler(LOGIN_METHOD_GUEST))
        }
    }

    fun loginWithGoogle(activity: Activity, listener: AuthActionListener) {
        Timber.tag(TAG).i("Logging in with Google")
        val client = mClient ?: return listener.onError(IllegalStateException("Google sign-in isn't set up"))
        mAuthListener = listener
        activity.startActivityForResult(client.signInIntent, AppRequestCodes.REQUEST_LOGIN_GOOGLE)
    }

    fun register(fullName: String,
                 email: String,
                 password: String,
                 listener: AuthActionListener) {
        mAuthListener = listener
        if (DeviceUtils.isFirebaseTestLabRun()) {
            // Force Firebase Test Lab session to use pre-existing account
            Timber.tag(TAG).i("Redirecting Firebase Test Lab registration to login")
            login(AppConstants.FIREBASE_TEST_LAB_EMAIL, AppConstants.FIREBASE_TEST_LAB_PASSWORD, listener)
        } else {
            Timber.tag(TAG).i("Registering using email")
            mAuth
                    ?.createUserWithEmailAndPassword(email, password)
                    ?.addOnCompleteListener(getRegistrationHandler(fullName))
        }
    }

    fun requestPasswordReset(email: String, listener: AuthActionListener) {
        Timber.tag(TAG).i("Requesting password reset for $email")
        mAuthListener = listener
        mAuth
                ?.sendPasswordResetEmail(email)
                ?.addOnCompleteListener(requestPasswordResetHandler(email))
    }

    fun logout(listener: AuthActionListener) {
        Timber.tag(TAG).i("Logging out")
        // Stores
        AppDatastore.destroy()
        AppDataSync.instance.signOut()
        // Local state
        EverlogApplication.graph.realUserSettings.setLoggedIn(false)
        // Before the user is cleared, which stops analytics crediting events to them
        EverlogApplication.graph.analytics.log("user_logout")
        EverlogApplication.graph.userSession.clearUser()
        AppLaunchManager.manager.clearAppUserData()
        EverlogApplication.graph.ratePrompts.clear()
        EverlogApplication.graph.appUpdateCooldown.clear()
        EverlogApplication.graph.homeNotifications.clear()
        EverlogApplication.graph.realUserSettings.clearUserPreferences()
        EverlogApplication.graph.planProgress.clearOngoingPlan()
        mAuth?.signOut()
        mClient?.signOut()?.addOnCompleteListener {
            listener.onLogout()
        }
    }

    // Handlers

    private fun handleGoogleLoginResult(data: Intent?) {
        val completedTask = GoogleSignIn.getSignedInAccountFromIntent(data)
        if (completedTask.isSuccessful) {
            Timber.tag(TAG).i("Google login accepted")
            try {
                val account = completedTask.getResult(ApiException::class.java)
                if (account != null && account.idToken != null) {
                    if (DeviceUtils.isFirebaseTestLabRun()) {
                        Timber.tag(TAG).i("Using Firebase Test Lab account")
                        // Force Firebase Test Lab session to use pre-existing account
                        mAuth
                                ?.signInWithEmailAndPassword(AppConstants.FIREBASE_TEST_LAB_EMAIL, AppConstants.FIREBASE_TEST_LAB_PASSWORD)
                                ?.addOnCompleteListener(getLoginHandler(LOGIN_METHOD_EMAIL))
                    } else {
                        Timber.tag(TAG).i("Logging in with Google credential")
                        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                        mAuth
                                ?.signInWithCredential(credential)
                                ?.addOnCompleteListener(getLoginHandler(LOGIN_METHOD_GOOGLE))
                    }
                } else {
                    Timber.tag(TAG).i("Invalid Google account")
                    handleAuthError(Exception("Failed to login to Google: account is null or token missing"), mAuthListener)
                }
            } catch (e: ApiException) {
                e.printStackTrace()
                Timber.tag(TAG).e(e)
                handleAuthError(Exception("Failed to login to Google: " + e.message), mAuthListener)
            }
        } else {
            Timber.tag(TAG).i("Google login cancelled")
            handleAuthError(Exception("Failed to login to Google: " + completedTask.exception!!.message), mAuthListener)
        }
    }

    private fun handleAuthError(throwable: Throwable?, listener: AuthActionListener?) {
        if (throwable != null) {
            throwable.printStackTrace()
            Timber.tag(TAG).e(throwable)
            var msg = "Could not perform operation at this time. Please try again"
            if (!TextUtils.isEmpty(throwable.message)) {
                msg = throwable.message.toString()
            }
            listener?.onError(Exception(msg))
        }
    }

    private fun getLoginHandler(method: String): OnCompleteListener<AuthResult> {
        return OnCompleteListener { task ->
            if (task.isSuccessful && mAuth?.currentUser != null) {
                Timber.tag(TAG).i("Login handler success")
                val user = UserDto.buildUser(mAuth!!.currentUser!!)
                val userJustRegistered = task.result?.additionalUserInfo?.isNewUser == true
                if (userJustRegistered) {
                    logRegistered(user.id, method)
                } else {
                    EverlogApplication.graph.analytics.log("user_logged_in", "method" to method)
                }
                finishLocalLogin(user, userJustRegistered)
            } else {
                Timber.tag(TAG).i("Login handler error")
                handleAuthError(task.exception ?: Exception("Couldn't login at this time. Please try again"), mAuthListener)
            }
        }
    }

    private fun getRegistrationHandler(fullName: String): OnCompleteListener<AuthResult> {
        return OnCompleteListener { task: Task<AuthResult> ->
            if (task.isSuccessful) {
                if (mAuthListener != null && mAuth!!.currentUser != null) {
                    Timber.tag(TAG).i("Register handler success")
                    // Set user's full name
                    val changeRequest = UserProfileChangeRequest.Builder()
                            .setDisplayName(fullName)
                            .build()
                    // Update user profile
                    mAuth?.currentUser?.updateProfile(changeRequest)?.addOnCompleteListener {
                        val user = UserDto.buildUser(mAuth!!.currentUser!!)
                        logRegistered(user.id, LOGIN_METHOD_EMAIL)
                        finishLocalLogin(user, task.result?.additionalUserInfo?.isNewUser == true)
                    }
                }
            } else {
                Timber.tag(TAG).i("Register handler error")
                handleAuthError(task.exception ?: Exception("Couldn't register at this time. Please try again"), mAuthListener)
            }
        }
    }

    private fun requestPasswordResetHandler(email: String): OnCompleteListener<Void> {
        return OnCompleteListener { task ->
            if (task.isSuccessful) {
                Timber.tag(TAG).i("Password reset email has been sent to $email")
                mAuthListener?.onResetPasswordSuccess()
            } else {
                mAuthListener?.onError(
                        task.exception ?:
                        Exception("Couldn't send email to $email -- try again later"))
            }
        }
    }

    private fun finishLocalLogin(user: UserDto, justRegistered: Boolean) {
        /*
         * Discovered something that looks like a bug in Firestore where set(..., merge=true)
         * overwrites the user subscription even if no subscription is provided. We are therefore
         * forced to reload the user profile when login/reg finishes to make sure we have the latest
         * version, even if it doesn't exist yet
         */
        val block = Runnable {
            saveUser(user)
            EverlogApplication.graph.realUserSettings.setLoggedIn(true)
            mAuthListener?.onSuccess(user, justRegistered)
        }
        // This is required here for the refresh to work
        EverlogApplication.graph.userSession.updateUser(user)
        refreshLocalUser(object : OnStoreItemListener<UserDto> {
            override fun onItemLoaded(item: UserDto, fromCache: Boolean) {
                block.run()
            }

            override fun onItemLoadingError(throwable: Throwable) {
                block.run()
            }
        })
    }

    // Firebase

    fun saveUser(user: UserDto) {
        if (BuildConfig.DEBUG) {
            Timber.tag(TAG).i("Saving user profile: user=%s", user)
        } else {
            Timber.tag(TAG).i("Saving user profile")
        }
        EverlogApplication.graph.userSession.updateUser(user)
        AppDatastore.userStore().create(user, SetOptions.merge())
    }

    private fun refreshLocalUser(listener: OnStoreItemListener<UserDto>) {
        Timber.tag(TAG).i("Refreshing user profile")
        AppDatastore.userStore().getItem(EverlogApplication.graph.userSession.user()?.id, object : OnStoreItemListener<UserDto> {
            override fun onItemLoaded(item: UserDto, fromCache: Boolean) {
                if (BuildConfig.DEBUG) {
                    Timber.tag(TAG).i("User profile refreshed: user=%s", item)
                } else {
                    Timber.tag(TAG).i("User profile refreshed")
                }
                listener.onItemLoaded(item, fromCache)
            }

            override fun onItemLoadingError(throwable: Throwable) {
                Timber.tag(TAG).e(throwable)
                listener.onItemLoadingError(throwable)
            }
        })
    }

    // Setup

    private fun setupGoogleClient() {
        val options = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
                .requestIdToken(AppContext.getString(R.string.default_web_client_id))
                .requestEmail()
                .build()
        mClient = GoogleSignIn.getClient(AppContext, options)
        mAuth = FirebaseAuth.getInstance()
    }


    private fun logRegistered(userId: String?, method: String) =
        EverlogApplication.graph.analytics.log("user_registered", "userId" to userId, "method" to method)
}