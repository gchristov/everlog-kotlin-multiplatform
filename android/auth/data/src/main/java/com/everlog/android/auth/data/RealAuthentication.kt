package com.everlog.android.auth.data

import com.everlog.android.common.kotlin.AppBuild
import android.content.Intent
import android.text.TextUtils
import com.everlog.android.auth.data.model.UserDto
import com.everlog.android.auth.data.store.AuthStores
import com.everlog.android.common.analytics.Analytics
import com.everlog.android.common.data.store.OnStoreItemListener
import com.everlog.android.common.kotlin.AppContext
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
import dev.zacsweers.metro.AppScope
import dev.zacsweers.metro.ContributesBinding
import dev.zacsweers.metro.Inject
import dev.zacsweers.metro.SingleIn
import timber.log.Timber

@SingleIn(AppScope::class)
@ContributesBinding(AppScope::class)
@Inject
class RealAuthentication(
    private val config: AuthConfig,
    private val session: UserSession,
    private val loginState: LoginState,
    private val signOut: SignOut,
    private val analytics: Analytics,
    // Debug builds log the user's profile in full
    private val build: AppBuild,
    private val stores: AuthStores,
) : Authentication {

    private companion object {
        const val TAG = "AuthManager"

        // How the user signed in or registered, as analytics logs it
        const val LOGIN_METHOD_GUEST = "guest"
        const val LOGIN_METHOD_EMAIL = "email"
        const val LOGIN_METHOD_GOOGLE = "google"

        // The account Firebase Test Lab runs sign in with, whichever way they try to
        const val TEST_LAB_EMAIL = "hello@cloudtestlabaccounts.com"
        const val TEST_LAB_PASSWORD = "KTI4We2uSTfl"
    }

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val googleClient: GoogleSignInClient = GoogleSignIn.getClient(
        AppContext,
        GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(config.googleWebClientId)
            .requestEmail()
            .build()
    )

    override val isLoggedIn: Boolean
        get() = loginState.loggedIn() && auth.currentUser != null

    override val isTestLabAccount: Boolean
        get() = auth.currentUser?.email == TEST_LAB_EMAIL

    private val isTestLabRun: Boolean
        get() = isTestLabDevice(AppContext) || isTestLabAccount

    override fun initialize(listener: AuthActionListener) {
        when {
            isLoggedIn -> {
                val uid = auth.currentUser!!.uid
                val saved = savedUserFor(uid, session.user())
                if (saved != null) {
                    Timber.tag(TAG).i("Initializing with the saved user")
                    // The store updates the saved user when the document arrives
                    stores.userStore().getItem(uid, object : OnStoreItemListener<UserDto> {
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
                stores.userStore().getItem(uid, object : OnStoreItemListener<UserDto> {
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
            loginState.loggedIn() -> {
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

    override fun login(email: String, password: String, listener: AuthActionListener) {
        var fEmail = email
        var fPassword = password
        if (isTestLabRun) {
            Timber.tag(TAG).i("Redirecting Firebase Test Lab anonymous login to email login")
            fEmail = TEST_LAB_EMAIL
            fPassword = TEST_LAB_PASSWORD
        } else {
            Timber.tag(TAG).i("Logging in using email")
        }
        auth.signInWithEmailAndPassword(fEmail, fPassword)
            .addOnCompleteListener(loginHandler(LOGIN_METHOD_EMAIL, listener))
    }

    override fun loginAnonymously(listener: AuthActionListener) {
        if (isTestLabRun) {
            Timber.tag(TAG).i("Redirecting Firebase Test Lab anonymous login to email login")
            login(TEST_LAB_EMAIL, TEST_LAB_PASSWORD, listener)
        } else {
            Timber.tag(TAG).i("Logging in anonymously")
            auth.signInAnonymously()
                .addOnCompleteListener(loginHandler(LOGIN_METHOD_GUEST, listener))
        }
    }

    override fun googleSignInIntent(): Intent {
        Timber.tag(TAG).i("Logging in with Google")
        return googleClient.signInIntent
    }

    override fun loginWithGoogle(result: Intent?, listener: AuthActionListener) {
        val completedTask = GoogleSignIn.getSignedInAccountFromIntent(result)
        if (completedTask.isSuccessful) {
            Timber.tag(TAG).i("Google login accepted")
            try {
                val account = completedTask.getResult(ApiException::class.java)
                if (account != null && account.idToken != null) {
                    if (isTestLabRun) {
                        Timber.tag(TAG).i("Using Firebase Test Lab account")
                        auth.signInWithEmailAndPassword(TEST_LAB_EMAIL, TEST_LAB_PASSWORD)
                            .addOnCompleteListener(loginHandler(LOGIN_METHOD_EMAIL, listener))
                    } else {
                        Timber.tag(TAG).i("Logging in with Google credential")
                        val credential = GoogleAuthProvider.getCredential(account.idToken, null)
                        auth.signInWithCredential(credential)
                            .addOnCompleteListener(loginHandler(LOGIN_METHOD_GOOGLE, listener))
                    }
                } else {
                    Timber.tag(TAG).i("Invalid Google account")
                    handleAuthError(Exception("Failed to login to Google: account is null or token missing"), listener)
                }
            } catch (e: ApiException) {
                Timber.tag(TAG).e(e)
                handleAuthError(Exception("Failed to login to Google: " + e.message), listener)
            }
        } else {
            Timber.tag(TAG).i("Google login cancelled")
            handleAuthError(Exception("Failed to login to Google: " + completedTask.exception?.message), listener)
        }
    }

    override fun register(fullName: String, email: String, password: String, listener: AuthActionListener) {
        if (isTestLabRun) {
            Timber.tag(TAG).i("Redirecting Firebase Test Lab registration to login")
            login(TEST_LAB_EMAIL, TEST_LAB_PASSWORD, listener)
        } else {
            Timber.tag(TAG).i("Registering using email")
            auth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(registrationHandler(fullName, listener))
        }
    }

    override fun requestPasswordReset(email: String, listener: AuthActionListener) {
        Timber.tag(TAG).i("Requesting password reset for $email")
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    Timber.tag(TAG).i("Password reset email has been sent to $email")
                    listener.onResetPasswordSuccess()
                } else {
                    listener.onError(task.exception ?: Exception("Couldn't send email to $email -- try again later"))
                }
            }
    }

    override fun logout(listener: AuthActionListener) {
        Timber.tag(TAG).i("Logging out")
        loginState.setLoggedIn(false)
        signOut.clearSignedInState()
        auth.signOut()
        googleClient.signOut().addOnCompleteListener {
            listener.onLogout()
        }
    }

    override fun saveUser(user: UserDto) {
        if (build.isDebug) {
            Timber.tag(TAG).i("Saving user profile: user=%s", user)
        } else {
            Timber.tag(TAG).i("Saving user profile")
        }
        session.updateUser(user)
        stores.userStore().create(user, SetOptions.merge())
    }

    private fun handleAuthError(throwable: Throwable, listener: AuthActionListener) {
        Timber.tag(TAG).e(throwable)
        val msg = throwable.message.takeUnless { TextUtils.isEmpty(it) } ?: "Could not perform operation at this time. Please try again"
        listener.onError(Exception(msg))
    }

    private fun loginHandler(method: String, listener: AuthActionListener): OnCompleteListener<AuthResult> {
        return OnCompleteListener { task ->
            val firebaseUser = auth.currentUser
            if (task.isSuccessful && firebaseUser != null) {
                Timber.tag(TAG).i("Login handler success")
                val user = UserDto.buildUser(firebaseUser)
                val userJustRegistered = task.result?.additionalUserInfo?.isNewUser == true
                if (userJustRegistered) {
                    logRegistered(user.id, method)
                } else {
                    analytics.log("user_logged_in", "method" to method)
                }
                finishLocalLogin(user, userJustRegistered, listener)
            } else {
                Timber.tag(TAG).i("Login handler error")
                handleAuthError(task.exception ?: Exception("Couldn't login at this time. Please try again"), listener)
            }
        }
    }

    private fun registrationHandler(fullName: String, listener: AuthActionListener): OnCompleteListener<AuthResult> {
        return OnCompleteListener { task: Task<AuthResult> ->
            if (task.isSuccessful) {
                val firebaseUser = auth.currentUser ?: return@OnCompleteListener
                Timber.tag(TAG).i("Register handler success")
                val changeRequest = UserProfileChangeRequest.Builder()
                    .setDisplayName(fullName)
                    .build()
                firebaseUser.updateProfile(changeRequest).addOnCompleteListener {
                    val user = UserDto.buildUser(auth.currentUser!!)
                    logRegistered(user.id, LOGIN_METHOD_EMAIL)
                    finishLocalLogin(user, task.result?.additionalUserInfo?.isNewUser == true, listener)
                }
            } else {
                Timber.tag(TAG).i("Register handler error")
                handleAuthError(task.exception ?: Exception("Couldn't register at this time. Please try again"), listener)
            }
        }
    }

    private fun finishLocalLogin(user: UserDto, justRegistered: Boolean, listener: AuthActionListener) {
        // Firestore's set(..., merge=true) can overwrite the user's subscription even when the write doesn't carry
        // one, so the profile is read back before it's saved, whether or not it exists yet
        val finish = {
            saveUser(user)
            loginState.setLoggedIn(true)
            listener.onSuccess(user, justRegistered)
        }
        // The refresh reads the user's id from the session
        session.updateUser(user)
        refreshLocalUser(object : OnStoreItemListener<UserDto> {
            override fun onItemLoaded(item: UserDto, fromCache: Boolean) = finish()

            override fun onItemLoadingError(throwable: Throwable) = finish()
        })
    }

    private fun refreshLocalUser(listener: OnStoreItemListener<UserDto>) {
        Timber.tag(TAG).i("Refreshing user profile")
        stores.userStore().getItem(session.user()?.id, object : OnStoreItemListener<UserDto> {
            override fun onItemLoaded(item: UserDto, fromCache: Boolean) {
                if (build.isDebug) {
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

    private fun logRegistered(userId: String?, method: String) =
        analytics.log("user_registered", "userId" to userId, "method" to method)
}
