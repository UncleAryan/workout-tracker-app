package com.example.workouttrackerapp.data

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
/*
By far the newest concept for me for learning
how to store different kinda of data in Android Development.

I chose Android's built-in key-value store called SharedPreferences.
Data is serialized from User list to JSON using Gson. Allowing us to
store objects as string.

I am aware in professional development Room or real databases are used.
This was just the easiest and simplest for me to implement and aligns
with the needs of this application.
 */
class WorkoutStorage(context: Context) {
    private val sharedPreferences = context.getSharedPreferences("workout_shared_preferences", Context.MODE_PRIVATE)
    private val KEY_USERS = "users"

    // load users, else return empty if no users saved
    fun loadUsers(): MutableList<User> {
        val jsonString = sharedPreferences.getString(KEY_USERS, null) ?: return mutableListOf()
        val type = object : TypeToken<MutableList<User>>(){}.type // object as the generic type
        val userList: MutableList<User> = Gson().fromJson(jsonString, type)
        return userList
    }

    // save list of users
    fun saveUsers(users: List<User>) {
        val json = Gson().toJson(users)
        sharedPreferences.edit().putString(KEY_USERS, json).apply()
    }
}

