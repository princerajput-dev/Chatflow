package com.example.chatflow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.chatflow.data.local.dao.MessageDao
import com.example.chatflow.data.local.entity.MessageEntity

@Database(entities = [MessageEntity ::class] , version = 1)
abstract class ChatDatabase : RoomDatabase() {
    // explore our Dao so repo can use it
    abstract fun messageDao() : MessageDao
    companion object
    {
        //Singleton Pattern (companion object + @Volatile + synchronized):
        // Ensures that only one single instance of the database is ever created across the entire app,
        // preventing memory leaks and database lock conflicts.
        @Volatile
        private var INSTANCE : ChatDatabase?=null

        fun getDatabase(context: Context) : ChatDatabase
        {
            return INSTANCE ?: synchronized(this)
            {
                val instance = Room.databaseBuilder(
                context.applicationContext ,
                ChatDatabase::class.java ,
                "chatFlow_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
