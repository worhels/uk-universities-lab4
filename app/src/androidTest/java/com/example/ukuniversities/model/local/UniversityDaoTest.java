package com.example.ukuniversities.model.local;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import android.content.Context;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.Observer;
import androidx.room.Room;
import androidx.test.core.app.ApplicationProvider;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

@RunWith(AndroidJUnit4.class)
public final class UniversityDaoTest {
    private UniversityDatabase database;

    @Before
    public void setUp() {
        Context context = ApplicationProvider.getApplicationContext();
        database = Room.inMemoryDatabaseBuilder(context, UniversityDatabase.class)
                .allowMainThreadQueries()
                .build();
    }

    @After
    public void tearDown() {
        database.close();
    }

    @Test
    public void searchReadsMatchingRowsFromRoomCaseInsensitively() throws InterruptedException {
        UniversityDao dao = database.universityDao();
        dao.upsertAll(Arrays.asList(
                new UniversityEntity("oxford", "University of Oxford", "United Kingdom", "GB",
                        null, "[]", "[]"),
                new UniversityEntity("bath", "University of Bath", "United Kingdom", "GB",
                        null, "[]", "[]")));

        List<UniversityEntity> result = observeOnce(dao.search("oXf"));

        assertEquals(1, result.size());
        assertEquals("University of Oxford", result.get(0).name);
        assertEquals(2, dao.getAllSnapshot().size());
    }

    @Test
    public void searchMatchesDomainFromRoom() throws InterruptedException {
        UniversityDao dao = database.universityDao();
        dao.upsertAll(Arrays.asList(
                new UniversityEntity("oxford", "University of Oxford", "United Kingdom", "GB",
                        null, "[\"oxford.ac.uk\"]", "[]"),
                new UniversityEntity("bath", "University of Bath", "United Kingdom", "GB",
                        null, "[\"bath.ac.uk\"]", "[]")));

        List<UniversityEntity> result = observeOnce(dao.search("BATH.AC.UK"));

        assertEquals(1, result.size());
        assertEquals("University of Bath", result.get(0).name);
        assertEquals(2, dao.getAllSnapshot().size());
    }

    private List<UniversityEntity> observeOnce(LiveData<List<UniversityEntity>> liveData)
            throws InterruptedException {
        CountDownLatch ready = new CountDownLatch(1);
        AtomicReference<List<UniversityEntity>> value = new AtomicReference<>();
        Observer<List<UniversityEntity>> observer = rows -> {
            if (rows != null) {
                value.set(rows);
                ready.countDown();
            }
        };
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> liveData.observeForever(observer));
        boolean delivered = ready.await(5, TimeUnit.SECONDS);
        InstrumentationRegistry.getInstrumentation().runOnMainSync(
                () -> liveData.removeObserver(observer));
        assertTrue("Room search result was not delivered", delivered);
        return value.get();
    }
}
