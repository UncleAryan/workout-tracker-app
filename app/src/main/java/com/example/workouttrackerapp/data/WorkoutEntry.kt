package com.example.workouttrackerapp.data

/*
Using data class so I get the inbuilt methods.

This is 1 workout, each time I update this workout I
want to create a new WorkoutEntry while keeping the old
one for comparisons and other analysis later in the project.
 */

data class WorkoutEntry (
    val sets: Int,
    val reps: Int,
    val weightImperial: Double, // lbs (i will have functionality to covert to kg later)
    val date: Long  // timestamp
)