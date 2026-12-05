package com.example.ukuniversities.viewmodel;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.ViewModel;

import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.repository.UniversityRepository;

public final class UniversityDetailsViewModel extends ViewModel {
    private final LiveData<UniversityEntity> university;

    public UniversityDetailsViewModel(UniversityRepository repository, String id) {
        university = repository.observeUniversity(id);
    }

    public LiveData<UniversityEntity> getUniversity() { return university; }
}
