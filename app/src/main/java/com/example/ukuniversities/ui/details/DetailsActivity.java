package com.example.ukuniversities.ui.details;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.ukuniversities.R;
import com.example.ukuniversities.UniversityApplication;
import com.example.ukuniversities.mapper.UniversityMapper;
import com.example.ukuniversities.model.local.UniversityEntity;
import com.example.ukuniversities.repository.UniversityRepository;
import com.example.ukuniversities.ui.EdgeToEdge;
import com.example.ukuniversities.viewmodel.UniversityDetailsViewModel;
import com.example.ukuniversities.viewmodel.UniversityDetailsViewModelFactory;
import com.google.android.material.button.MaterialButton;

import java.util.List;
import java.util.Date;

public final class DetailsActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "university_id";
    public static final String EXTRA_SOURCE = "data_source";
    public static final String EXTRA_SYNC_TIME = "last_sync_time";
    private String source;
    private long lastSyncTime;
    private boolean contentShown;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);
        EdgeToEdge.apply(this, findViewById(R.id.detailsRoot));
        View detailContent = findViewById(R.id.detailContent);
        detailContent.setAlpha(0f);
        detailContent.setTranslationY(8f * getResources().getDisplayMetrics().density);
        findViewById(R.id.backButton).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        String id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null || id.isEmpty()) {
            finish();
            return;
        }
        source = getIntent().getStringExtra(EXTRA_SOURCE);
        if (!UniversityRepository.SOURCE_REMOTE.equals(source)) source = UniversityRepository.SOURCE_CACHE;
        lastSyncTime = getIntent().getLongExtra(EXTRA_SYNC_TIME, 0L);
        UniversityRepository repository = ((UniversityApplication) getApplication()).getRepository();
        UniversityDetailsViewModel model = new ViewModelProvider(this,
                new UniversityDetailsViewModelFactory(repository, id)).get(UniversityDetailsViewModel.class);
        model.getUniversity().observe(this, this::render);
    }

    private void render(UniversityEntity university) {
        if (university == null) return;
        ((TextView) findViewById(R.id.detailName)).setText(university.name);
        ((TextView) findViewById(R.id.detailLocation)).setText(university.country);
        ((TextView) findViewById(R.id.detailCode)).setText(emptyDash(university.alphaTwoCode));
        ((TextView) findViewById(R.id.detailProvince)).setText(emptyDash(university.stateProvince));

        List<String> domains = UniversityMapper.readList(university.domainsJson);
        ((TextView) findViewById(R.id.domainCount)).setText(domains.size()
                + (domains.size() == 1 ? " ENTRY" : " ENTRIES"));
        ((TextView) findViewById(R.id.detailDomains)).setText(domains.isEmpty() ? "No domains listed" : String.join("\n", domains));

        List<String> pages = UniversityMapper.readList(university.webPagesJson);
        ((TextView) findViewById(R.id.webPageCount)).setText(pages.size()
                + (pages.size() == 1 ? " LINK" : " LINKS"));
        LinearLayout webPages = findViewById(R.id.detailWebPages);
        webPages.removeAllViews();
        for (String page : pages) {
            TextView link = new TextView(this);
            link.setText(page);
            link.setTextColor(getColor(R.color.accent));
            link.setTextSize(12);
            link.setPadding(0, 8, 0, 8);
            webPages.addView(link);
        }
        MaterialButton open = findViewById(R.id.openWebsite);
        open.setEnabled(!pages.isEmpty());
        open.setOnClickListener(v -> openWebsite(pages.isEmpty() ? null : pages.get(0)));
        ((TextView) findViewById(R.id.recordIdValue)).setText(university.id);
        ((TextView) findViewById(R.id.metadataDomainCount)).setText(String.valueOf(domains.size()));
        ((TextView) findViewById(R.id.metadataPageCount)).setText(String.valueOf(pages.size()));
        boolean remote = UniversityRepository.SOURCE_REMOTE.equals(source);
        TextView sourceBadge = findViewById(R.id.detailSourceBadge);
        sourceBadge.setText(remote ? "●  REMOTE" : "●  CACHE");
        sourceBadge.setBackgroundResource(remote ? R.drawable.bg_status_remote : R.drawable.bg_status_cache);
        sourceBadge.setTextColor(getColor(remote ? R.color.accent : R.color.success));
        ((TextView) findViewById(R.id.detailSourceValue)).setText(remote ? "Remote API" : "Room database");
        ((TextView) findViewById(R.id.detailSource)).setText(
                remote ? "Updated from remote" : "Loaded from cache");
        ((TextView) findViewById(R.id.detailSource)).setTextColor(
                getColor(remote ? R.color.accent : R.color.success));
        ((TextView) findViewById(R.id.detailLastSync)).setText(formatSyncTime(lastSyncTime));
        if (!contentShown) {
            contentShown = true;
            View content = findViewById(R.id.detailContent);
            content.animate().alpha(1f).translationY(0f).setDuration(180L).start();
        }
    }

    private void openWebsite(String address) {
        if (address == null) return;
        Uri uri = Uri.parse(address);
        String scheme = uri.getScheme();
        if (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme)) {
            Toast.makeText(this, "Website address is not valid", Toast.LENGTH_SHORT).show();
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW, uri));
        } catch (ActivityNotFoundException error) {
            Toast.makeText(this, "No browser is available", Toast.LENGTH_SHORT).show();
        }
    }

    private String emptyDash(String value) {
        return value == null || value.trim().isEmpty() ? "—" : value;
    }

    private String formatSyncTime(long timestamp) {
        if (timestamp <= 0L) return "Not synchronized yet";
        Date date = new Date(timestamp);
        return DateFormat.getDateFormat(this).format(date) + "  ·  "
                + DateFormat.getTimeFormat(this).format(date);
    }
}
