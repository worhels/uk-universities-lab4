package com.example.ukuniversities.repository;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Observer;
import androidx.lifecycle.Transformations;

import com.example.ukuniversities.mapper.UniversityMapper;
import com.example.ukuniversities.model.local.UniversityDao;
import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.model.remote.UniversityApi;
import com.example.ukuniversities.model.remote.UniversityDto;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

public final class UniversityRepositoryTest {
    @Rule
    public final InstantTaskExecutorRule instantTaskExecutorRule = new InstantTaskExecutorRule();

    private MockWebServer server;
    private MemoryUniversityDao dao;
    private UniversityRepository repository;

    @Before
    public void setUp() throws IOException {
        server = new MockWebServer();
        server.start();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(JacksonConverterFactory.create())
                .build();
        dao = new MemoryUniversityDao();
        repository = new UniversityRepository(dao, retrofit.create(UniversityApi.class));
    }

    @After
    public void tearDown() throws IOException {
        server.shutdown();
    }

    @Test
    public void addsUpdatesSkipsIdenticalResponseAndDeduplicates() throws Exception {
        String north = university("North University", "north.ac.uk", "https://north.ac.uk");
        String south = university("South University", "south.ac.uk", "https://south.ac.uk");
        server.enqueue(jsonResponse("[" + north + "," + south + "," + north + "]"));

        UniversityRepository.SyncState first = refreshAndAwait(false, 1);

        assertEquals(2, first.count);
        assertTrue("A successful refresh must include its completion timestamp",
                first.lastSuccessfulSyncAt > 0L);
        assertEquals(2, dao.size());
        assertEquals(1, dao.upsertCalls);
        assertEquals(0, dao.deleteCalls);
        assertRequestIsUniversitySearch();

        server.enqueue(jsonResponse("[" + north + "," + south + "]"));
        UniversityRepository.SyncState identical = refreshAndAwait(false, 2);

        assertEquals(2, identical.count);
        assertEquals(1, dao.upsertCalls);
        assertEquals(0, dao.deleteCalls);
        assertRequestIsUniversitySearch();

        String changedNorth = university("North University", "north.ac.uk", "https://new.north.ac.uk");
        String west = university("West University", "west.ac.uk", "https://west.ac.uk");
        server.enqueue(jsonResponse("[" + changedNorth + "," + west + "]"));
        UniversityRepository.SyncState changed = refreshAndAwait(false, 3);

        assertEquals(2, changed.count);
        assertEquals(2, dao.size());
        assertNotNull(dao.findByName("West University"));
        assertEquals(Collections.singletonList("https://new.north.ac.uk"),
                UniversityMapper.readList(dao.findByName("North University").webPagesJson));
        assertEquals(2, dao.upsertCalls);
        assertEquals(1, dao.deleteCalls);
        assertTrue(dao.findByName("South University") == null);
        assertRequestIsUniversitySearch();
    }

    @Test
    public void keepsExistingRoomCacheWhenServerFails() throws Exception {
        UniversityEntity cached = entity("Oxford University", "ox.ac.uk", "https://ox.ac.uk");
        dao.seed(cached);
        dao.resetWriteCounts();
        server.enqueue(new MockResponse().setResponseCode(503).setBody("unavailable"));

        UniversityRepository.SyncState result = refreshAndAwait(true, 1);

        assertEquals(UniversityRepository.SOURCE_CACHE, result.source);
        assertNotNull(result.error);
        assertEquals(0L, result.lastSuccessfulSyncAt);
        assertEquals(1, result.count);
        assertEquals(1, dao.size());
        assertEquals(cached.webPagesJson, dao.findByName("Oxford University").webPagesJson);
        assertEquals(0, dao.upsertCalls);
        assertEquals(0, dao.deleteCalls);
        assertRequestIsUniversitySearch();
    }

    @Test
    public void searchesCachedRowsThroughRepositoryDao() throws Exception {
        dao.seed(entity("University of Oxford", "ox.ac.uk", "https://ox.ac.uk"));
        dao.seed(entity("University of Bath", "bath.ac.uk", "https://bath.ac.uk"));

        List<UniversityEntity> result = observeOnce(repository.observeUniversities("oXf"));

        assertEquals(1, result.size());
        assertEquals("University of Oxford", result.get(0).name);
        assertEquals(2, observeCountOnce(repository.observeTotalCount()));
        assertEquals(0, server.getRequestCount());
    }

    private UniversityRepository.SyncState refreshAndAwait(boolean expectError, int requestCount)
            throws InterruptedException {
        CountDownLatch finished = new CountDownLatch(1);
        Observer<UniversityRepository.SyncState> observer = state -> {
            if (state != null && !state.loading
                    && server.getRequestCount() >= requestCount
                    && (state.source.equals(UniversityRepository.SOURCE_REMOTE)
                    || (expectError && state.error != null))) {
                finished.countDown();
            }
        };
        repository.getSyncState().observeForever(observer);
        repository.refresh();
        boolean completed = finished.await(5, TimeUnit.SECONDS);
        repository.getSyncState().removeObserver(observer);
        assertTrue("Repository refresh did not finish", completed);
        return repository.getSyncState().getValue();
    }

    private List<UniversityEntity> observeOnce(LiveData<List<UniversityEntity>> liveData)
            throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        AtomicReference<List<UniversityEntity>> value = new AtomicReference<>();
        Observer<List<UniversityEntity>> observer = rows -> {
            value.set(rows);
            ready.countDown();
        };
        liveData.observeForever(observer);
        boolean delivered = ready.await(5, TimeUnit.SECONDS);
        liveData.removeObserver(observer);
        assertTrue("Room search result was not delivered", delivered);
        return value.get();
    }

    private int observeCountOnce(LiveData<Integer> liveData) throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        AtomicReference<Integer> value = new AtomicReference<>();
        Observer<Integer> observer = count -> {
            value.set(count);
            ready.countDown();
        };
        liveData.observeForever(observer);
        boolean delivered = ready.await(5, TimeUnit.SECONDS);
        liveData.removeObserver(observer);
        assertTrue("Room total count was not delivered", delivered);
        return value.get();
    }

    private void assertRequestIsUniversitySearch() throws InterruptedException {
        okhttp3.mockwebserver.RecordedRequest request = server.takeRequest(1, TimeUnit.SECONDS);
        assertNotNull(request);
        assertEquals("GET", request.getMethod());
        assertEquals("United Kingdom", request.getRequestUrl().queryParameter("country"));
    }

    private static MockResponse jsonResponse(String json) {
        return new MockResponse().setResponseCode(200)
                .setHeader("Content-Type", "application/json; charset=utf-8")
                .setBody(json);
    }

    private static String university(String name, String domain, String website) {
        return "{\"name\":\"" + name + "\",\"country\":\"United Kingdom\","
                + "\"alpha_two_code\":\"GB\",\"state-province\":null,"
                + "\"domains\":[\"" + domain + "\"],\"web_pages\":[\"" + website + "\"]}";
    }

    private static UniversityEntity entity(String name, String domain, String website) {
        UniversityDto dto = new UniversityDto();
        dto.name = name;
        dto.country = "United Kingdom";
        dto.alphaTwoCode = "GB";
        dto.domains = Collections.singletonList(domain);
        dto.webPages = Collections.singletonList(website);
        return UniversityMapper.toEntity(dto);
    }

    private static final class MemoryUniversityDao implements UniversityDao {
        private final Map<String, UniversityEntity> rows = new HashMap<>();
        private final MutableLiveData<List<UniversityEntity>> all = new MutableLiveData<>(new ArrayList<>());
        int upsertCalls;
        int deleteCalls;

        @Override
        public LiveData<List<UniversityEntity>> observeAll() {
            return all;
        }

        @Override
        public LiveData<List<UniversityEntity>> search(String query) {
            String normalized = query.toLowerCase(Locale.ROOT);
            return Transformations.map(all, values -> {
                List<UniversityEntity> matches = new ArrayList<>();
                for (UniversityEntity value : values) {
                    if (value.name.toLowerCase(Locale.ROOT).contains(normalized)
                            || value.domainsJson.toLowerCase(Locale.ROOT).contains(normalized)) {
                        matches.add(value);
                    }
                }
                return matches;
            });
        }

        @Override
        public LiveData<UniversityEntity> observeById(String id) {
            return Transformations.map(all, values -> {
                for (UniversityEntity value : values) if (value.id.equals(id)) return value;
                return null;
            });
        }

        @Override
        public LiveData<Integer> observeCount() {
            return Transformations.map(all, List::size);
        }

        @Override
        public int count() {
            return rows.size();
        }

        @Override
        public List<UniversityEntity> getAllSnapshot() {
            return new ArrayList<>(rows.values());
        }

        @Override
        public void upsertAll(List<UniversityEntity> universities) {
            upsertCalls++;
            for (UniversityEntity university : universities) rows.put(university.id, university);
            publish();
        }

        @Override
        public void deleteByIds(List<String> ids) {
            if (ids.isEmpty()) return;
            deleteCalls++;
            for (String id : ids) rows.remove(id);
            publish();
        }

        void seed(UniversityEntity university) {
            rows.put(university.id, university);
            publish();
        }

        void resetWriteCounts() {
            upsertCalls = 0;
            deleteCalls = 0;
        }

        int size() {
            return rows.size();
        }

        UniversityEntity findByName(String name) {
            for (UniversityEntity row : rows.values()) if (row.name.equals(name)) return row;
            return null;
        }

        private void publish() {
            all.setValue(new ArrayList<>(rows.values()));
        }
    }
}
