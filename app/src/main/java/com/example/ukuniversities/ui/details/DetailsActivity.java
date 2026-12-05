package com.example.ukuniversities.ui.details;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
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
import com.example.ukuniversities.viewmodel.UniversityDetailsViewModel;
import com.example.ukuniversities.viewmodel.UniversityDetailsViewModelFactory;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public final class DetailsActivity extends AppCompatActivity {
    public static final String EXTRA_ID = "university_id";
    public static final String EXTRA_SOURCE = "data_source";
    private String source;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_details);
        findViewById(R.id.backButton).setOnClickListener(v -> getOnBackPressedDispatcher().onBackPressed());

        String id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null || id.isEmpty()) {
            finish();
            return;
        }
        source = getIntent().getStringExtra(EXTRA_SOURCE);
        if (!UniversityRepository.SOURCE_REMOTE.equals(source)) source = UniversityRepository.SOURCE_CACHE;
        UniversityRepository repository = ((UniversityApplication) getApplication()).getRepository();
        UniversityDetailsViewModel model = new ViewModelProvider(this,
                new UniversityDetailsViewModelFactory(repository, id)).get(UniversityDetailsViewModel.class);
        model.getUniversity().observe(this, this::render);
    }

    private void render(UniversityEntity university) {
        if (university == null) return;
        ((TextView) findViewById(R.id.detailName)).setText(university.name);
        ((TextView) findViewById(R.id.detailLocation)).setText(university.country);
        ((TextView) findViewById(R.id.detailCode)).setText("ALPHA TWO CODE   ·   " + emptyDash(university.alphaTwoCode));
        ((TextView) findViewById(R.id.detailProvince)).setText("State / province   ·   " + emptyDash(university.stateProvince));

        List<String> domains = UniversityMapper.readList(university.domainsJson);
        ((TextView) findViewById(R.id.detailDomains)).setText(domains.isEmpty() ? "No domains listed" : String.join("\n", domains));

        List<String> pages = UniversityMapper.readList(university.webPagesJson);
        LinearLayout webPages = findViewById(R.id.detailWebPages);
        webPages.removeAllViews();
        for (String page : pages) {
            TextView link = new TextView(this);
            link.setText(page);
            link.setTextColor(getColor(R.color.accent));
            link.setTextSize(14);
            link.setPadding(0, 6, 0, 6);
            webPages.addView(link);
        }
        MaterialButton open = findViewById(R.id.openWebsite);
        open.setEnabled(!pages.isEmpty());
        open.setOnClickListener(v -> openWebsite(pages.isEmpty() ? null : pages.get(0)));
        ((TextView) findViewById(R.id.detailSource)).setText(
                UniversityRepository.SOURCE_REMOTE.equals(source) ? "●  Updated from remote" : "●  Loaded from cache");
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
}
