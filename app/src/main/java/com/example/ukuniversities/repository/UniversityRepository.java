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
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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

    public LiveData<Integer> observeTotalCount() {
        return dao.observeCount();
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
                Map<String, UniversityEntity> receivedById = new LinkedHashMap<>();
                for (UniversityDto dto : response.body()) {
                    if (dto != null && dto.name != null && dto.country != null) {
                        UniversityEntity entity = UniversityMapper.toEntity(dto);
                        receivedById.put(entity.id, entity);
                    }
                }
                List<UniversityEntity> remoteItems = new ArrayList<>(receivedById.values());
                SyncChanges changes = compareWithCache(remoteItems, dao.getAllSnapshot());
                if (changes.hasChanges()) {
                    dao.applyChanges(changes.upserts, changes.deletedIds);
                    Log.i(DATABASE_TAG, "Room sync: added=" + changes.added
                            + ", updated=" + changes.updated + ", removed=" + changes.deletedIds.size());
                } else {
                    Log.i(DATABASE_TAG, "Remote data unchanged; skipped Room writes ("
                            + remoteItems.size() + " universities)");
                }
                Log.i(NETWORK_TAG, "HTTP " + response.code() + "; parsed " + remoteItems.size() + " universities");
                long successfulSyncAt = System.currentTimeMillis();
                syncState.postValue(SyncState.success(remoteItems.size(), successfulSyncAt));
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

    private SyncChanges compareWithCache(List<UniversityEntity> remoteItems,
                                         List<UniversityEntity> cachedItems) {
        Map<String, UniversityEntity> cachedById = new HashMap<>();
        for (UniversityEntity cached : cachedItems) cachedById.put(cached.id, cached);

        List<UniversityEntity> upserts = new ArrayList<>();
        int added = 0;
        int updated = 0;
        for (UniversityEntity remote : remoteItems) {
            UniversityEntity cached = cachedById.remove(remote.id);
            if (cached == null) {
                upserts.add(remote);
                added++;
            } else if (!sameContent(cached, remote)) {
                upserts.add(remote);
                updated++;
            }
        }
        return new SyncChanges(upserts, new ArrayList<>(cachedById.keySet()), added, updated);
    }

    private boolean sameContent(UniversityEntity left, UniversityEntity right) {
        return left.name.equals(right.name)
                && left.country.equals(right.country)
                && left.alphaTwoCode.equals(right.alphaTwoCode)
                && Objects.equals(left.stateProvince, right.stateProvince)
                && left.domainsJson.equals(right.domainsJson)
                && left.webPagesJson.equals(right.webPagesJson);
    }

    private static final class SyncChanges {
        final List<UniversityEntity> upserts;
        final List<String> deletedIds;
        final int added;
        final int updated;

        SyncChanges(List<UniversityEntity> upserts, List<String> deletedIds, int added, int updated) {
            this.upserts = upserts;
            this.deletedIds = deletedIds;
            this.added = added;
            this.updated = updated;
        }

        boolean hasChanges() {
            return !upserts.isEmpty() || !deletedIds.isEmpty();
        }
    }

    public static final class SyncState {
        public final boolean loading;
        public final String source;
        public final String error;
        public final int count;
        public final long lastSuccessfulSyncAt;

        private SyncState(boolean loading, String source, String error, int count,
                          long lastSuccessfulSyncAt) {
            this.loading = loading;
            this.source = source;
            this.error = error;
            this.count = count;
            this.lastSuccessfulSyncAt = lastSuccessfulSyncAt;
        }

        static SyncState idle() { return new SyncState(false, SOURCE_CACHE, null, 0, 0L); }
        static SyncState loading() { return new SyncState(true, SOURCE_CACHE, null, 0, 0L); }
        static SyncState success(int count, long syncAt) {
            return new SyncState(false, SOURCE_REMOTE, null, count, syncAt);
        }
        static SyncState cached(String error, int count) {
            return new SyncState(false, SOURCE_CACHE, error, count, 0L);
        }
        static SyncState error(String error) {
            return new SyncState(false, SOURCE_CACHE, error, 0, 0L);
        }
    }
}
