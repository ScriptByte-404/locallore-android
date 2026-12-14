package com.example.locallore.repo

import com.example.locallore.model.UserModel

interface UserRepo {

    fun login(email: String, password: String,  role : String, callback: (Boolean, String) -> Unit)

    fun register(fullName: String, email: String, password: String, role : String, callback: (Boolean, String, String) -> Unit)

    fun addUserToDatabase(id: String, model: UserModel, callback: (Boolean, String) -> Unit)

    fun editProfile(userId: String, model: UserModel, callback: (Boolean, String) -> Unit)

    fun deleteProfile(userId: String, callback: (Boolean, String) -> Unit)

    fun getUserById(id: String, callback: (Boolean, String, UserModel?) -> Unit)

    fun getAllUsers(callback: (Boolean, String,List<UserModel>?) -> Unit)

    fun logout(callback: (Boolean, String) -> Unit)

    fun forgotPassword(email: String, callback: (Boolean, String) -> Unit)
}