package com.example.ukuniversities.repository;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import android.util.Log;

import com.example.ukuniversities.mapper.UniversityMapper;
import com.example.ukuniversities.model.local.UniversityDao;
import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.model.remote.UniversityApi;
import com.example.ukuniversities.model.remote.UniversityDto;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicBoolean;

import retrofit2.Response;

public final class UniversityRepository {
    public static final String SOURCE_CACHE = "CACHE";
    public static final String SOURCE_REMOTE = "REMOTE";
    private static final String NETWORK_TAG = "UniversityNetwork";
    private static final String DATABASE_TAG = "UniversityDatabase";

    private final UniversityDao dao;
    private final UniversityApi api;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final AtomicBoolean refreshing = new AtomicBoolean(false);
    private final MutableLiveData<SyncState> syncState = new MutableLiveData<>(SyncState.idle());

    public UniversityRepository(UniversityDao dao, UniversityApi api) {
        this.dao = dao;
        this.api = api;
    }

    public LiveData<List<UniversityEntity>> observeUniversities(String query) {
        return query == null || query.trim().isEmpty() ? dao.observeAll() : dao.search(query.trim());
    }

    public LiveData<UniversityEntity> observeUniversity(String id) {
        return dao.observeById(id);
    }

    public LiveData<SyncState> getSyncState() {
        return syncState;
    }

    public void refresh() {
        if (!refreshing.compareAndSet(false, true)) return;
        syncState.postValue(SyncState.loading());
        io.execute(() -> {
            try {
                Log.i(NETWORK_TAG, "GET /search?country=United%20Kingdom");
                Response<List<UniversityDto>> response = api.getUniversities("United Kingdom").execute();
                if (!response.isSuccessful() || response.body() == null) {
                    throw new IOException("Server returned HTTP " + response.code());
                }
                List<UniversityEntity> items = new ArrayList<>();
                for (UniversityDto dto : response.body()) {
                    if (dto != null && dto.name != null && dto.country != null) {
                        items.add(UniversityMapper.toEntity(dto));
                    }
                }
                dao.replaceAll(items);
                Log.i(NETWORK_TAG, "HTTP " + response.code() + "; parsed " + items.size() + " universities");
                Log.i(DATABASE_TAG, "Room cache replaced atomically with " + items.size() + " universities");
                syncState.postValue(SyncState.success(items.size()));
            } catch (Exception error) {
                int cached = dao.count();
                Log.w(NETWORK_TAG, "Refresh failed: " + error.getClass().getSimpleName());
                Log.i(DATABASE_TAG, cached > 0
                        ? "Using Room cache with " + cached + " universities"
                        : "Room cache is empty; no offline records are available");
                syncState.postValue(cached > 0
                        ? SyncState.cached(error.getMessage(), cached)
                        : SyncState.error(error.getMessage()));
            } finally {
                refreshing.set(false);
            }
        });
    }

    public static final class SyncState {
        public final boolean loading;
        public final String source;
        public final String error;
        public final int count;

        private SyncState(boolean loading, String source, String error, int count) {
            this.loading = loading;
            this.source = source;
            this.error = error;
            this.count = count;
        }

        static SyncState idle() { return new SyncState(false, SOURCE_CACHE, null, 0); }
        static SyncState loading() { return new SyncState(true, SOURCE_CACHE, null, 0); }
        static SyncState success(int count) { return new SyncState(false, SOURCE_REMOTE, null, count); }
        static SyncState cached(String error, int count) { return new SyncState(false, SOURCE_CACHE, error, count); }
        static SyncState error(String error) { return new SyncState(false, SOURCE_CACHE, error, 0); }
    }
}
