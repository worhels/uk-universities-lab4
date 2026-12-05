package com.example.ukuniversities.ui.list;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ukuniversities.R;
import com.example.ukuniversities.UniversityApplication;
import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.repository.UniversityRepository;
import com.example.ukuniversities.ui.details.DetailsActivity;
import com.example.ukuniversities.viewmodel.UniversityListViewModel;
import com.example.ukuniversities.viewmodel.UniversityListViewModelFactory;
import com.google.android.material.button.MaterialButton;

public final class ListActivity extends AppCompatActivity {
    private UniversityAdapter adapter;
    private UniversityListViewModel viewModel;
    private TextView sourceIndicator;
    private TextView sourceValue;
    private TextView countValue;
    private TextView emptyState;
    private TextView errorMessage;
    private ProgressBar loading;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);

        UniversityRepository repository = ((UniversityApplication) getApplication()).getRepository();
        viewModel = new ViewModelProvider(this, new UniversityListViewModelFactory(repository))
                .get(UniversityListViewModel.class);

        RecyclerView list = findViewById(R.id.universityList);
        list.setLayoutManager(new LinearLayoutManager(this));
        adapter = new UniversityAdapter(this::openDetails);
        list.setAdapter(adapter);

        sourceIndicator = findViewById(R.id.sourceIndicator);
        sourceValue = findViewById(R.id.sourceValue);
        countValue = findViewById(R.id.countValue);
        emptyState = findViewById(R.id.emptyState);
        errorMessage = findViewById(R.id.errorMessage);
        loading = findViewById(R.id.loading);

        EditText search = findViewById(R.id.searchInput);
        viewModel.getQuery().observe(this, value -> {
            if (!search.getText().toString().equals(value)) search.setText(value);
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s.toString());
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        ((MaterialButton) findViewById(R.id.refreshButton)).setOnClickListener(v -> viewModel.refresh());

        viewModel.getUniversities().observe(this, universities -> {
            adapter.submitList(universities);
            countValue.setText(String.valueOf(universities == null ? 0 : universities.size()));
            emptyState.setVisibility(universities == null || universities.isEmpty() ? View.VISIBLE : View.GONE);
        });
        viewModel.getSyncState().observe(this, state -> {
            loading.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            boolean remote = UniversityRepository.SOURCE_REMOTE.equals(state.source);
            sourceIndicator.setText(remote ? "●  REMOTE" : "●  CACHE");
            sourceIndicator.setTextColor(getColor(remote ? R.color.accent : R.color.success));
            sourceValue.setText(remote ? "Remote API" : "Room cache");
            errorMessage.setVisibility(state.error == null ? View.GONE : View.VISIBLE);
            if (state.error != null) {
                errorMessage.setText(state.count > 0
                        ? "Offline · showing saved data. Refresh failed: " + state.error
                        : "Could not load universities: " + state.error);
            }
        });

        if (savedInstanceState == null) viewModel.refresh();
    }

    private void openDetails(UniversityEntity university) {
        Intent intent = new Intent(this, DetailsActivity.class);
        intent.putExtra(DetailsActivity.EXTRA_ID, university.id);
        UniversityRepository.SyncState state = viewModel.getSyncState().getValue();
        intent.putExtra(DetailsActivity.EXTRA_SOURCE,
                state != null && UniversityRepository.SOURCE_REMOTE.equals(state.source)
                        ? UniversityRepository.SOURCE_REMOTE : UniversityRepository.SOURCE_CACHE);
        startActivity(intent);
    }
}
