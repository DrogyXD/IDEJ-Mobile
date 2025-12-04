package com.example.idejmobile.data.repository

import com.example.idejmobile.data.api.ApiClient
import com.example.idejmobile.data.api.UserApiService
import com.example.idejmobile.data.model.User

class UserRepository {

    private val api = ApiClient.retrofit.create(UserApiService::class.java)

    suspend fun login(email: String, password: String) =
        api.login(mapOf("email" to email, "password" to password))

    suspend fun getUsers() = api.getUsers()

    suspend fun createUser(user: User) = api.createUser(user)

    suspend fun updateUser(id: Int, user: User) = api.updateUser(id, user)

    suspend fun deleteUser(id: Int) = api.deleteUser(id)
}
