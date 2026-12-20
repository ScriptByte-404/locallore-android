package com.example.locallore.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class UserModel(
    val id : String = "",
    val fullName : String = "",
    val email : String = "",
    val role : String = ""
){
 fun toMap(): Map<String, Any> {
    return mapOf(
        "id" to id,
        "fullName" to fullName,
        "email" to email,
        "role" to role
    )
 }
}
