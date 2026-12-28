package com.example.locallore.repo

import com.example.locallore.model.UserModel
import com.example.locallore.repo.UserRepo
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlin.collections.toMap

class UserRepoImpl : UserRepo {

    val auth = FirebaseAuth.getInstance()

    val database = FirebaseDatabase.getInstance()

    val ref: DatabaseReference = database.getReference("users");


    override fun login(
        email: String,
        password: String,
        role: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "Login Successful")
                } else {
                    callback(false, "${it.exception?.message}: Login Failed")
                }
            }
    }

    override fun register(
        fullName: String,
        email: String,
        password: String,
        role: String,
        callback: (Boolean, String, String) -> Unit
    ) {
        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(
                        true,
                        "Registered successfully",
                        "${auth.currentUser?.uid}"
                    )
                } else {
                    callback(
                        false,
                        "${it.exception?.message}",
                        ""
                    )
                }
            }
    }

    override fun addUserToDatabase(
        id: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(id).setValue(model)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User Added Successfully")
                } else {
                    callback(false, "${it.exception}: User Not Added")
                }
            }
    }

    override fun editProfile(
        userId: String,
        model: UserModel,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).updateChildren(model.toMap())
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User Edited Successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun deleteProfile(
        userId: String,
        callback: (Boolean, String) -> Unit
    ) {
        ref.child(userId).removeValue()
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(true, "User Deleted Successfully")
                } else {
                    callback(false, "${it.exception}")
                }
            }
    }

    override fun getUserById(
        id: String,
        callback: (Boolean, String, UserModel?) -> Unit
    ) {
        ref.child(id).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if(snapshot.exists()) {
                    val user = snapshot.getValue(UserModel::class.java)

                    if (user != null) {
                        callback(true, "User Found", user)
                    }
                }
            }

            override fun onCancelled(error: DatabaseError) {

                callback(false, error.message, null)
            }
        })
    }

    override fun getAllUsers(callback: (Boolean, String, List<UserModel>?) -> Unit) {
        ref.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                if (snapshot.exists()) {
                    val _allUsers = mutableListOf<UserModel>()

                    for (data in snapshot.children) {
                        val user = data.getValue(UserModel::class.java)
                        if (user != null) {
                            _allUsers.add(user)
                        }
                    }
                    callback(true, "fetched", _allUsers)
                } else {
                    callback(true, "No users found", emptyList())
                }
            }

            override fun onCancelled(error: DatabaseError) {
                callback(false, error.message, null)
            }
        })
    }

    override fun logout(callback: (Boolean, String) -> Unit) {
        try {
            auth.signOut()
            callback(true, "logout successful")
        } catch (e: Exception) {
            callback(false, "${e.message}")
        }
    }

    override fun forgotPassword(
        email: String,
        callback: (Boolean, String) -> Unit
    ) {
        auth.sendPasswordResetEmail(email)
            .addOnCompleteListener {
                if (it.isSuccessful) {
                    callback(
                        true,
                        "If an account exists for this email, a reset link has been sent."
                    )
                } else {
                    val errorCode =
                        (it.exception as? com.google.firebase.auth.FirebaseAuthException)?.errorCode

                    callback(false, passwordResetErrorMessage(errorCode))
                }
            }
    }

}
