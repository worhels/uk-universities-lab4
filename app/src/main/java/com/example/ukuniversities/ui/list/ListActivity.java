package com.example.ukuniversities.ui.list;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Date;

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
    private TextView lastSyncValue;
    private TextView resultsLabel;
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
        lastSyncValue = findViewById(R.id.lastSyncValue);
        resultsLabel = findViewById(R.id.resultsLabel);
        emptyState = findViewById(R.id.emptyState);
        errorMessage = findViewById(R.id.errorMessage);
        loading = findViewById(R.id.loading);
        android.content.SharedPreferences syncPreferences = getSharedPreferences("lab4_sync", MODE_PRIVATE);
        long lastSyncEpoch = syncPreferences.getLong("last_sync_epoch", 0L);
        renderLastSync(lastSyncEpoch);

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
            int count = universities == null ? 0 : universities.size();
            countValue.setText(String.valueOf(count));
            resultsLabel.setText("RESULTS  ·  " + count);
            boolean empty = universities == null || universities.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (empty) {
                emptyState.setText(search.getText().length() > 0
                        ? "NO MATCHING RECORDS\nSearch names or domains, or clear the filter."
                        : "DIRECTORY IS EMPTY\nRefresh to load the UK catalogue.");
            }
        });
        viewModel.getSyncState().observe(this, state -> {
            loading.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            boolean remote = UniversityRepository.SOURCE_REMOTE.equals(state.source);
            boolean offline = state.error != null;
            String status = state.loading ? "SYNCING" : remote ? "REMOTE" : offline ? "OFFLINE" : "CACHE";
            int statusBackground = state.loading ? R.drawable.bg_status_syncing
                    : remote ? R.drawable.bg_status_remote
                    : offline ? R.drawable.bg_status_offline : R.drawable.bg_status_cache;
            int statusColor = state.loading || remote ? R.color.accent
                    : offline ? R.color.danger : R.color.success;
            sourceIndicator.setText("●  " + status);
            sourceIndicator.setBackgroundResource(statusBackground);
            sourceIndicator.setTextColor(getColor(statusColor));
            sourceValue.setText(state.loading ? "Checking remote…"
                    : remote ? "Remote API" : offline ? "Room cache" : "Local Room");
            adapter.setSourceStatus(status);
            errorMessage.setVisibility(state.error == null ? View.GONE : View.VISIBLE);
            if (state.error != null) {
                errorMessage.setText(state.count > 0
                        ? "OFFLINE  /  ROOM CACHE ACTIVE\nCould not refresh the directory. Saved records remain available."
                        : "REMOTE UNAVAILABLE\nNo cached records yet. Check the connection and retry.");
            }
            if (remote && !state.loading) {
                long syncTime = System.currentTimeMillis();
                syncPreferences.edit().putLong("last_sync_epoch", syncTime).apply();
                renderLastSync(syncTime);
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
        intent.putExtra(DetailsActivity.EXTRA_SYNC_TIME,
                getSharedPreferences("lab4_sync", MODE_PRIVATE).getLong("last_sync_epoch", 0L));
        startActivity(intent);
    }

    private void renderLastSync(long epochMillis) {
        String value = epochMillis > 0
                ? DateFormat.getTimeFormat(this).format(new Date(epochMillis))
                : "—";
        lastSyncValue.setText("LAST SYNC  ·  " + value);
    }
}
