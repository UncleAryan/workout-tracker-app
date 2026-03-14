package com.example.workouttrackerapp

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.workouttrackerapp.data.User
import com.example.workouttrackerapp.data.WorkoutStorage
import java.util.UUID

/*
User can create a local account or log into an existing local account.

 */
class MainActivity : AppCompatActivity() {
    // lateinit since I cannot init them yet as layout isn't loaded
    private lateinit var workoutStorage: WorkoutStorage
    private lateinit var users: MutableList<User>
    private lateinit var etNewUserName: EditText
    private lateinit var btnAddUser: Button
    private lateinit var lvUsers: ListView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // init everything
        workoutStorage = WorkoutStorage(this)
        users = workoutStorage.loadUsers()
        etNewUserName = findViewById(R.id.etNewUserName)
        btnAddUser = findViewById(R.id.btnAddUser)
        lvUsers = findViewById(R.id.lvUsers)

        refreshUserList()

        btnAddUser.setOnClickListener {
            val userName = etNewUserName.text.toString().trim()
            if (userName.isEmpty()) {
                Toast.makeText(this, "Invalid Name", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            // generate unique ID strings
            val newUser = User(id= UUID.randomUUID().toString(), userName=userName)
            users.add(newUser)
            workoutStorage.saveUsers(users)
            etNewUserName.setText("")
            refreshUserList()
        }

        // open workout list
        lvUsers.setOnItemClickListener {
            _, _, position, _ ->
            val selectedUser = users[position]
            val intent = Intent(this, WorkoutListActivity::class.java)
            intent.putExtra("USER_ID", selectedUser.id)
            startActivity(intent)
        }
    }

    // refresh ListView whenever User changes
    private fun refreshUserList() {
        val names = users.map { it.userName }
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, names)
        lvUsers.adapter = adapter
    }

    // account for if data changes while on a different Activity
    override fun onResume() {
        super.onResume()
        users = workoutStorage.loadUsers()
        refreshUserList()
    }
}