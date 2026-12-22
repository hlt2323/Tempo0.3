package com.tempo.app

import android.app.Application
import com.tempo.app.data.local.TempoDatabase
import com.tempo.app.data.local.DatabaseSeeder
import com.tempo.app.data.repository.TempoRepository
import com.tempo.app.data.session.SessionManager

class TempoApplication : Application() {
    lateinit var database: TempoDatabase
    lateinit var repository: TempoRepository
    lateinit var session: SessionManager

    override fun onCreate() {
        super.onCreate()
        database = TempoDatabase.create(this)
        repository = TempoRepository(database)
        session = SessionManager(this)
        DatabaseSeeder.seed(database)
    }
}
