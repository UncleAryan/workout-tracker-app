package com.example.workouttrackerapp

import android.content.Intent
import android.os.Bundle
import android.os.PersistableBundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.workouttrackerapp.data.User
import com.example.workouttrackerapp.data.Workout
import com.example.workouttrackerapp.data.WorkoutEntry
import com.example.workouttrackerapp.data.WorkoutStorage
import java.util.UUID

/*
Shows workouts for that local user.
Can add new exercise with info about sets/reps/weight
Select existing exercise to update sets/reps/weight (WorkoutDetailActivity)
 */
class WorkoutListActivity : AppCompatActivity() {
    private lateinit var workoutStorage: WorkoutStorage
    private lateinit var users: MutableList<User>
    private lateinit var currentUser: User

    // init UI
    private lateinit var tvTitle: TextView
    private lateinit var etExerciseName: EditText
    private lateinit var etSets: EditText
    private lateinit var etReps: EditText
    private lateinit var etWeight: EditText
    private lateinit var btnAddWorkout: Button
    private lateinit var lvWorkouts: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_workout_list)

        workoutStorage = WorkoutStorage(this)
        users = workoutStorage.loadUsers()

        // get ID from MainActivity and find matching user
        val userID = intent.getStringExtra("USER_ID")
        currentUser = users.find { it.id == userID } ?: run {
            Toast.makeText(this, "User Not Found", Toast.LENGTH_SHORT).show()
            close()
            return
        }

        // get UI components
        tvTitle = findViewById(R.id.tvTitle)
        etExerciseName = findViewById(R.id.etExerciseName)
        etSets = findViewById(R.id.etSets)
        etReps = findViewById(R.id.etReps)
        etWeight = findViewById(R.id.etWeight)
        btnAddWorkout = findViewById(R.id.btnAddWorkout)
        lvWorkouts = findViewById(R.id.lvWorkouts)

        tvTitle.text = "${currentUser.userName}'s Workouts"

        refreshWorkoutList()

        btnAddWorkout.setOnClickListener {
            val exerciseName = etExerciseName.text.toString().trim()
            val sets = etSets.text.toString().toIntOrNull()
            val reps = etReps.text.toString().toIntOrNull()
            val weight = etWeight.text.toString().toDoubleOrNull()

            // error checking so we don't crash
            if (exerciseName.isEmpty() || sets == null || reps == null || weight == null) {
                Toast.makeText(this, "Invalid Input", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val workoutEntry = WorkoutEntry(sets=sets, reps=reps, weightImperial=weight, date=System.currentTimeMillis())
            val workout = Workout(id=UUID.randomUUID().toString(), exerciseName=exerciseName, historyOfEntries=listOf(workoutEntry))
            currentUser = currentUser.copy(workouts = currentUser.workouts + workout)
            saveCurrentUser()
            clearInputs()
            refreshWorkoutList()
        }

        lvWorkouts.setOnItemClickListener { _, _, position, _ ->
            val workout = currentUser.workouts[position]
            val intent = Intent(this, WorkoutDetailActivity::class.java)
            intent.putExtra("USER_ID", currentUser.id)
            intent.putExtra("WORKOUT_ID", workout.id)
            startActivity(intent)
        }
    }

    // current user is updated one, so we swap out the old user object with it
    private fun saveCurrentUser() {
        val index = users.indexOfFirst { it.id == currentUser.id }
        if (index != -1) {
            users[index] = currentUser
        }
        workoutStorage.saveUsers(users)
    }

    // show most recently added workout stats in the list
    private fun refreshWorkoutList() {
        val items = currentUser.workouts.map {
            workout ->
            val latest = workout.historyOfEntries.lastOrNull()
            if (latest == null) {
                workout.exerciseName
            } else {
                "${workout.exerciseName} - ${latest.sets}x${latest.reps} @ ${latest.weightImperial} lbs"
            }
        }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, items)
        lvWorkouts.adapter = adapter
    }

    private fun clearInputs() {
        etExerciseName.setText("")
        etSets.setText("")
        etReps.setText("")
        etWeight.setText("")
    }

    // reload for updates from WorkoutDetailActivity
    override fun onResume() {
        super.onResume()

        users = workoutStorage.loadUsers()
        currentUser = users.find { it.id == currentUser.id } ?: return
        refreshWorkoutList()
    }

    private fun close() {
        finish()
    }
}