package com.example.ukuniversities.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.Transformations;
import androidx.lifecycle.ViewModel;

import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.repository.UniversityRepository;

import java.util.List;

public final class UniversityListViewModel extends ViewModel {
    private final UniversityRepository repository;
    private final MutableLiveData<String> query = new MutableLiveData<>("");
    private final LiveData<List<UniversityEntity>> universities;

    public UniversityListViewModel(UniversityRepository repository) {
        this.repository = repository;
        universities = Transformations.switchMap(query, repository::observeUniversities);
    }

    public LiveData<List<UniversityEntity>> getUniversities() { return universities; }
    public LiveData<UniversityRepository.SyncState> getSyncState() { return repository.getSyncState(); }
    public LiveData<String> getQuery() { return query; }
    public void setQuery(String value) { query.setValue(value); }
    public void refresh() { repository.refresh(); }
}
