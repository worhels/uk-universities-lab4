package com.example.ukuniversities.ui.list;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.format.DateFormat;
import android.animation.ObjectAnimator;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageButton;
import android.widget.ProgressBar;
import android.widget.TextView;

import java.util.Date;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.recyclerview.widget.DefaultItemAnimator;

import com.example.ukuniversities.R;
import com.example.ukuniversities.UniversityApplication;
import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.repository.UniversityRepository;
import com.example.ukuniversities.ui.details.DetailsActivity;
import com.example.ukuniversities.ui.EdgeToEdge;
import com.example.ukuniversities.ui.list.LetterDistributionView;
import com.example.ukuniversities.viewmodel.UniversityListViewModel;
import com.example.ukuniversities.viewmodel.UniversityListViewModelFactory;
public final class ListActivity extends AppCompatActivity {
    private UniversityAdapter adapter;
    private UniversityListViewModel viewModel;
    private TextView sourceIndicator;
    private TextView sourceValue;
    private TextView countValue;
    private TextView lastSyncValue;
    private TextView resultsLabel;
    private View emptyState;
    private TextView emptyTitle;
    private TextView emptyDescription;
    private TextView errorMessage;
    private ProgressBar loading;
    private ImageButton clearSearchButton;
    private ImageButton refreshButton;
    private ObjectAnimator refreshAnimator;
    private String displayedStatus = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_list);
        EdgeToEdge.apply(this, findViewById(R.id.listRoot));

        UniversityRepository repository = ((UniversityApplication) getApplication()).getRepository();
        viewModel = new ViewModelProvider(this, new UniversityListViewModelFactory(repository))
                .get(UniversityListViewModel.class);

        RecyclerView list = findViewById(R.id.universityList);
        list.setLayoutManager(new LinearLayoutManager(this));
        DefaultItemAnimator itemAnimator = new DefaultItemAnimator();
        itemAnimator.setAddDuration(140L);
        itemAnimator.setRemoveDuration(120L);
        itemAnimator.setMoveDuration(140L);
        itemAnimator.setChangeDuration(100L);
        itemAnimator.setSupportsChangeAnimations(false);
        list.setItemAnimator(itemAnimator);
        adapter = new UniversityAdapter(this::openDetails);
        list.setAdapter(adapter);

        sourceIndicator = findViewById(R.id.sourceIndicator);
        sourceValue = findViewById(R.id.sourceValue);
        countValue = findViewById(R.id.countValue);
        lastSyncValue = findViewById(R.id.lastSyncValue);
        resultsLabel = findViewById(R.id.resultsLabel);
        emptyState = findViewById(R.id.emptyState);
        emptyTitle = findViewById(R.id.emptyTitle);
        emptyDescription = findViewById(R.id.emptyDescription);
        errorMessage = findViewById(R.id.errorMessage);
        loading = findViewById(R.id.loading);
        clearSearchButton = findViewById(R.id.clearSearchButton);
        refreshButton = findViewById(R.id.refreshButton);
        LetterDistributionView alphaChart = findViewById(R.id.alphaChart);
        TextView indexCount = findViewById(R.id.indexCount);
        android.content.SharedPreferences syncPreferences = getSharedPreferences("lab4_sync", MODE_PRIVATE);
        long lastSyncEpoch = syncPreferences.getLong("last_sync_epoch", 0L);
        renderLastSync(lastSyncEpoch);
        refreshButton.setOnClickListener(v -> viewModel.refresh());
        clearSearchButton.setOnClickListener(v -> {
            EditText input = findViewById(R.id.searchInput);
            input.setText("");
            input.requestFocus();
        });

        EditText search = findViewById(R.id.searchInput);
        viewModel.getQuery().observe(this, value -> {
            if (!search.getText().toString().equals(value)) search.setText(value);
        });
        search.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) { }
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                viewModel.setQuery(s.toString());
                clearSearchButton.setVisibility(s.length() == 0 ? View.GONE : View.VISIBLE);
            }
            @Override public void afterTextChanged(Editable s) { }
        });
        clearSearchButton.setVisibility(search.length() == 0 ? View.GONE : View.VISIBLE);

        viewModel.getTotalCount().observe(this, count -> {
            int records = count == null ? 0 : count;
            countValue.setText(String.valueOf(records));
            indexCount.setText(String.format(java.util.Locale.ROOT, "A—Z  ·  %d RECORDS", records));
        });
        viewModel.getDirectory().observe(this, alphaChart::setUniversities);

        viewModel.getUniversities().observe(this, universities -> {
            adapter.submitList(universities);
            int count = universities == null ? 0 : universities.size();
            resultsLabel.setText("RESULTS  ·  " + count);
            boolean empty = universities == null || universities.isEmpty();
            emptyState.setVisibility(empty ? View.VISIBLE : View.GONE);
            if (empty) {
                boolean hasQuery = search.getText().length() > 0;
                emptyTitle.setText(hasQuery ? "NO MATCHING RECORDS" : "DIRECTORY IS EMPTY");
                emptyDescription.setText(hasQuery
                        ? "No institution or domain matches this query."
                        : "Refresh to load the UK catalogue.");
                findViewById(R.id.emptyClearSearch).setVisibility(hasQuery ? View.VISIBLE : View.GONE);
            }
        });
        viewModel.getSyncState().observe(this, state -> {
            loading.setVisibility(state.loading ? View.VISIBLE : View.GONE);
            updateRefreshAnimation(state.loading);
            boolean remote = UniversityRepository.SOURCE_REMOTE.equals(state.source);
            boolean offline = state.error != null;
            String status = state.loading ? "SYNCING" : remote ? "REMOTE" : offline ? "OFFLINE" : "CACHE";
            int statusBackground = state.loading ? R.drawable.bg_status_syncing
                    : remote ? R.drawable.bg_status_remote
                    : offline ? R.drawable.bg_status_offline : R.drawable.bg_status_cache;
            int statusColor = state.loading || remote ? R.color.accent
                    : offline ? R.color.danger : R.color.success;
            if (!status.equals(displayedStatus)) {
                displayedStatus = status;
                sourceIndicator.animate().cancel();
                sourceIndicator.setAlpha(0.55f);
                sourceIndicator.setText("●  " + status);
                sourceIndicator.setBackgroundResource(statusBackground);
                sourceIndicator.setTextColor(getColor(statusColor));
                sourceIndicator.animate().alpha(1f).setDuration(150L).start();
            }
            sourceValue.setText(state.loading ? "Checking remote…"
                    : remote ? "Remote API" : offline ? "Room cache" : "Local Room");
            adapter.setSourceStatus(status);
            errorMessage.setVisibility(state.error == null ? View.GONE : View.VISIBLE);
            if (state.error != null) {
                errorMessage.setText(state.count > 0
                        ? "OFFLINE  /  ROOM CACHE ACTIVE\nCould not refresh the directory. Saved records remain available."
                        : "REMOTE UNAVAILABLE\nNo cached records yet. Check the connection and retry.");
            }
            if (remote && !state.loading && state.lastSuccessfulSyncAt > 0L) {
                long persistedSync = syncPreferences.getLong("last_sync_epoch", 0L);
                if (state.lastSuccessfulSyncAt > persistedSync) {
                    syncPreferences.edit().putLong("last_sync_epoch", state.lastSuccessfulSyncAt).apply();
                }
                renderLastSync(state.lastSuccessfulSyncAt);
            }
        });

        findViewById(R.id.emptyClearSearch).setOnClickListener(v -> {
            search.setText("");
            search.requestFocus();
        });

        if (savedInstanceState == null) viewModel.refresh();
    }

    private void updateRefreshAnimation(boolean syncing) {
        if (syncing) {
            if (refreshAnimator == null) {
                refreshAnimator = ObjectAnimator.ofFloat(refreshButton, View.ROTATION, 0f, 360f);
                refreshAnimator.setDuration(900L);
                refreshAnimator.setRepeatCount(ObjectAnimator.INFINITE);
            }
            if (!refreshAnimator.isStarted()) refreshAnimator.start();
        } else if (refreshAnimator != null) {
            refreshAnimator.cancel();
            refreshButton.setRotation(0f);
        }
    }

    @Override
    protected void onDestroy() {
        if (refreshAnimator != null) refreshAnimator.cancel();
        super.onDestroy();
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
