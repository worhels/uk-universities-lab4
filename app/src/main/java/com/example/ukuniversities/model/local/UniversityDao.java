package com.example.ukuniversities.model.local;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Transaction;

import java.util.List;

@Dao
public interface UniversityDao {
    @Query("SELECT * FROM universities ORDER BY name COLLATE NOCASE")
    LiveData<List<UniversityEntity>> observeAll();

    @Query("SELECT * FROM universities WHERE name LIKE '%' || :query || '%' COLLATE NOCASE ORDER BY name COLLATE NOCASE")
    LiveData<List<UniversityEntity>> search(String query);

    @Query("SELECT * FROM universities WHERE id = :id LIMIT 1")
    LiveData<UniversityEntity> observeById(String id);

    @Query("SELECT COUNT(*) FROM universities")
    int count();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<UniversityEntity> universities);

    @Transaction
    default void replaceAll(List<UniversityEntity> universities) {
        deleteAll();
        insertAll(universities);
    }

    @Query("DELETE FROM universities")
    void deleteAll();
}
