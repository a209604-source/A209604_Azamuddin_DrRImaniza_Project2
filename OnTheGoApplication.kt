package com.example.a209604_azamuddin_drrimaniza_project2

import android.app.Application
import com.example.a209604_azamuddin_drrimaniza_lab05.data.AppDatabase
import com.example.a209604_azamuddin_drrimaniza_lab05.data.AppRepository

class OnTheGoApplication : Application() {
    // Lazily create DB and repository, available to the whole app
    val database by lazy { AppDatabase.getDatabase(this) }
    val repository by lazy { AppRepository(database) }
}
