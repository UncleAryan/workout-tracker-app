package com.example.workouttrackerapp.data

/*
This is the local user. There is no server or backend.
Each user has their own list of workouts.
This allows for the ability to track multiple people on the same device.
 */
data class User (
    val id: String,
    val userName: String,
    val workouts: List<Workout> = emptyList()
)