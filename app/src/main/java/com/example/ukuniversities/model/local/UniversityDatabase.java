package com.example.ukuniversities.model.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

@Database(entities = {UniversityEntity.class}, version = 1, exportSchema = false)
public abstract class UniversityDatabase extends RoomDatabase {
    private static volatile UniversityDatabase instance;

    public abstract UniversityDao universityDao();

    public static UniversityDatabase getInstance(Context context) {
        if (instance == null) {
            synchronized (UniversityDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(),
                            UniversityDatabase.class, "universities.db").build();
                }
            }
        }
        return instance;
    }
}
