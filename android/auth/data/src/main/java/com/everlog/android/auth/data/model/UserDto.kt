package com.everlog.android.auth.data.model

import com.everlog.android.common.data.model.FirestoreDto
import com.everlog.android.common.firebase.FirestoreFields
import com.everlog.android.pro.data.model.ProSubscriptionDto
import com.google.firebase.auth.FirebaseUser
import java.io.Serializable
import java.util.*

data class UserDto (

        var id: String? = null,
        var displayName: String? = null,
        var email: String? = null,
        var photoUrl: String? = null,
        var createdDate: Long = 0,

        // Pro

        var subscription: ProSubscriptionDto? = null

) : Serializable, FirestoreDto {

    companion object {

        @JvmStatic
        fun buildUser(account: FirebaseUser): UserDto {
            val user = UserDto()
            user.id = account.uid
            user.displayName = account.displayName
            user.email = account.email
            if (account.photoUrl != null) {
                user.photoUrl = account.photoUrl.toString()
            }
            user.createdDate = account.metadata?.creationTimestamp ?: 0
            return user
        }
    }

    override fun documentId(): String {
        return id!!
    }

    override fun asMap(): MutableMap<String, Any?> {
        val map: MutableMap<String, Any?> = HashMap()
        map["id"] = id
        map["displayName"] = displayName
        map["email"] = email
        map["photoUrl"] = photoUrl
        map[FirestoreFields.CREATED_DATE] = createdDate
        if (subscription != null) {
            map["subscription"] = subscription?.asMap()
        }
        return map
    }
}
