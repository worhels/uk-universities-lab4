package com.example.ukuniversities;

import android.app.Application;

import com.example.ukuniversities.model.local.UniversityDatabase;
import com.example.ukuniversities.model.remote.UniversityApi;
import com.example.ukuniversities.repository.UniversityRepository;

import retrofit2.Retrofit;
import retrofit2.converter.jackson.JacksonConverterFactory;

public final class UniversityApplication extends Application {
    private UniversityRepository repository;

    @Override
    public void onCreate() {
        super.onCreate();
        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl("http://universities.hipolabs.com/")
                .addConverterFactory(JacksonConverterFactory.create())
                .build();
        repository = new UniversityRepository(
                UniversityDatabase.getInstance(this).universityDao(),
                retrofit.create(UniversityApi.class));
    }

    public UniversityRepository getRepository() {
        return repository;
    }
}
