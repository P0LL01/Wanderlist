package com.etraveli.wanderlist.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import org.junit.rules.ExternalResource

class InMemoryDatabaseRule : ExternalResource() {
    lateinit var database: WanderlistDatabase
        private set                                   // the tests may read it, not replace it

    override fun before() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, WanderlistDatabase::class.java).build()
    }

    override fun after() {
        database.close()
    }
}