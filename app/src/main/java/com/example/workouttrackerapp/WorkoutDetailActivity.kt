package com.example.workouttrackerapp

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.workouttrackerapp.data.WorkoutEntry
import com.example.workouttrackerapp.data.WorkoutStorage
import java.text.SimpleDateFormat
import java.util.*

// Shows history of entries of the selected exercise.
class WorkoutDetailActivity : AppCompatActivity() {
    private lateinit var workoutStorage: WorkoutStorage
    private var userIndex = -1
    private var workoutIndex = -1

    // UI
    private lateinit var tvExerciseTitle: TextView
    private lateinit var tvHistory: TextView
    private lateinit var etSets: EditText
    private lateinit var etReps: EditText
    private lateinit var etWeight: EditText
    private lateinit var btnUpdate: Button

    // format long into some readable date
    private val dateFormat = SimpleDateFormat("MM dd yyyy, hh:mm a", Locale.getDefault())

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_detail)

        workoutStorage = WorkoutStorage(this)
        val users = workoutStorage.loadUsers()
        val userID = intent.getStringExtra("USER_ID")
        val workoutID = intent.getStringExtra("WORKOUT_ID")
        userIndex = users.indexOfFirst { it.id == userID }
        if (userIndex == -1) {
            finish()
            return
        }
        val user = users[userIndex]

        workoutIndex = user.workouts.indexOfFirst { it.id == workoutID }
        if (workoutIndex == -1) {
            finish()
            return
        }
        val workout = user.workouts[workoutIndex]

        tvExerciseTitle = findViewById(R.id.tvExerciseTitle)
        tvHistory = findViewById(R.id.tvHistory)
        etSets = findViewById(R.id.etSets)
        etReps = findViewById(R.id.etReps)
        etWeight = findViewById(R.id.etWeight)
        btnUpdate = findViewById(R.id.btnUpdate)

        tvExerciseTitle.text = workout.exerciseName

        // fill with the most recent entry
        workout.historyOfEntries.lastOrNull()?.let { latest ->
            etSets.setText(latest.sets.toString())
            etReps.setText(latest.reps.toString())
            etWeight.setText(latest.weightImperial.toString())
        }

        displayHistory(workout.historyOfEntries)

        btnUpdate.setOnClickListener {
            val sets = etSets.text.toString().toIntOrNull()
            val reps = etReps.text.toString().toIntOrNull()
            val weight = etWeight.text.toString().toDoubleOrNull()

            if (sets == null || reps == null || weight == null) {
                Toast.makeText(this, "Please fill in all fields correctly", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // this is the new current after update
            val newEntry = WorkoutEntry(sets = sets, reps = reps, weightImperial = weight, date = System.currentTimeMillis())

            // reloading users just to be safe when updating and adding onto history
            val freshUsers = workoutStorage.loadUsers()
            val freshUser = freshUsers[userIndex]
            val freshWorkout = freshUser.workouts[workoutIndex]
            val updatedWorkout = freshWorkout.copy(historyOfEntries = freshWorkout.historyOfEntries + newEntry)
            val updatedWorkouts = freshUser.workouts.toMutableList()
            updatedWorkouts[workoutIndex] = updatedWorkout

            val updatedUser = freshUser.copy(workouts = updatedWorkouts)
            freshUsers[userIndex] = updatedUser
            workoutStorage.saveUsers(freshUsers)

            displayHistory(updatedWorkout.historyOfEntries)
            Toast.makeText(this, "Workout Updated", Toast.LENGTH_SHORT).show()
        }
    }

    // text summary of the entries
    private fun displayHistory(history: List<WorkoutEntry>) {
        if (history.isEmpty()) {
            tvHistory.text = "No History Yet"
            return
        }
        val sb = StringBuilder()
        history.reversed().forEachIndexed { index, entry ->
            val label = if (index == 0) "▶ Current" else "  Previous"
            val date = dateFormat.format(Date(entry.date))
            sb.appendLine("$label — ${entry.sets}x${entry.reps} @ ${entry.weightImperial}lbs")
            sb.appendLine("   Logged: $date")
            sb.appendLine()
        }
        tvHistory.text = sb.toString()
    }
}