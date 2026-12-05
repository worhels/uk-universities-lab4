package com.example.ukuniversities.viewmodel;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;

import com.example.ukuniversities.repository.UniversityRepository;

public final class UniversityListViewModelFactory implements ViewModelProvider.Factory {
    private final UniversityRepository repository;

    public UniversityListViewModelFactory(UniversityRepository repository) { this.repository = repository; }

    @NonNull
    @Override
    public <T extends ViewModel> T create(@NonNull Class<T> modelClass) {
        if (modelClass.isAssignableFrom(UniversityListViewModel.class)) {
            return modelClass.cast(new UniversityListViewModel(repository));
        }
        throw new IllegalArgumentException("Unknown ViewModel class");
    }
}
