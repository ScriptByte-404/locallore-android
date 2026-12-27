package com.example.locallore.viewmodel

import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.locallore.model.UserModel
import com.example.locallore.repo.UserRepo

class UserViewModel(val userrepo: UserRepo) : ViewModel() {
    private val _loading = MutableLiveData<Boolean>()
    val loading: MutableLiveData<Boolean> get() = _loading

    private val _users = MutableLiveData<UserModel?>()
    val users: MutableLiveData<UserModel?> get() = _users

    private val _allUsers = MutableLiveData<List<UserModel>?>()
    val allUsers: MutableLiveData<List<UserModel>?> get() = _allUsers

    fun login(email: String, password: String, role: String, callback: (Boolean, String) -> Unit) {
        _loading.postValue(true)
        try {
            userrepo.login(email, password, role) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun register(
        fullName: String,email: String, password: String,role: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userrepo.register(fullName,email, password,role) { success, msg, userID ->
                callback(success, msg, userID)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun addUserToDatabase(
        id: String, model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userrepo.addUserToDatabase(id, model) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun editProfile(
        userId: String, model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userrepo.editProfile(userId, model) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun deleteUser(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userrepo.deleteProfile(userId) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun getUserById(
        id: String,
    ) {
        _loading.postValue(true)
        try {
            userrepo.getUserById(id) { success, msg, user ->

                _users.postValue(user)

            }
        } finally {
            _loading.postValue(false)
        }
    }

    fun getAllUser() {
        _loading.postValue(true)
        userrepo.getAllUsers { _, _, list ->
            _allUsers.postValue(list)
            _loading.postValue(false)
        }
    }

    fun logout(callback: (Boolean, String) -> Unit) {

    }


    fun forgetPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        _loading.postValue(true)
        try {
            userrepo.forgotPassword(email) { success, msg ->
                callback(success, msg)
            }
        } finally {
            _loading.postValue(false)
        }
    }
}