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

    @Query("SELECT * FROM universities WHERE name LIKE '%' || :query || '%' COLLATE NOCASE OR domainsJson LIKE '%' || :query || '%' COLLATE NOCASE ORDER BY name COLLATE NOCASE")
    LiveData<List<UniversityEntity>> search(String query);

    @Query("SELECT * FROM universities WHERE id = :id LIMIT 1")
    LiveData<UniversityEntity> observeById(String id);

    @Query("SELECT COUNT(*) FROM universities")
    int count();

    @Query("SELECT COUNT(*) FROM universities")
    LiveData<Integer> observeCount();

    @Query("SELECT * FROM universities ORDER BY name COLLATE NOCASE")
    List<UniversityEntity> getAllSnapshot();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void upsertAll(List<UniversityEntity> universities);

    @Query("DELETE FROM universities WHERE id IN (:ids)")
    void deleteByIds(List<String> ids);

    @Transaction
    default void applyChanges(List<UniversityEntity> upserts, List<String> deletedIds) {
        if (!deletedIds.isEmpty()) deleteByIds(deletedIds);
        if (!upserts.isEmpty()) upsertAll(upserts);
    }
}
