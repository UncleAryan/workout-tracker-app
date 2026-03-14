package com.example.workouttrackerapp.data

/*
This is where I can store the list of WorkoutEntry's from oldest
to newest as they are updated for that specific local user.
 */

data class Workout (
    val id: String, // unique ID for each workout so we can find it without conflicting with exercise name
    val exerciseName: String,
    val historyOfEntries: List<WorkoutEntry> = emptyList()
)