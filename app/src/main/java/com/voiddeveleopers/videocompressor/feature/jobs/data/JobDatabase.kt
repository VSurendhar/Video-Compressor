package com.voiddeveleopers.videocompressor.feature.jobs.data

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [JobEntity::class, GroupEntity::class], version = 1)
abstract class JobDatabase : RoomDatabase() {
    abstract fun jobDao(): JobDao

    companion object {
        const val NAME = "video_compressor.db"
    }
}
