package com.example.ukuniversities.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.ukuniversities.repository.UniversityRepository;

public final class UniversityDetailsViewModelFactory implements ViewModelProvider.Factory {
    private final UniversityRepository repository;
    private final String id;

    public UniversityDetailsViewModelFactory(UniversityRepository repository, String id) {
        this.repository = repository;
        this.id = id;
    }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(UniversityDetailsViewModel.class)) {
            return modelClass.cast(new UniversityDetailsViewModel(repository, id));
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
