package com.aistudyplanner.app.ui.summarizer;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.aistudyplanner.app.R;
import com.aistudyplanner.app.ai.AiNotesSummarizer;
import com.aistudyplanner.app.utils.PdfHelper;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.progressindicator.LinearProgressIndicator;
import com.google.android.material.textfield.TextInputEditText;

import java.io.File;

public class AiSummarizerActivity extends AppCompatActivity {

    private AiSummarizerViewModel vm;
    private TextInputEditText inputText;
    private TextView summaryText, bulletsText, keyPointsText, emptyResult;
    private View resultCard, summarySection, bulletsSection, keyPointsSection;
    private MaterialButton summarizeBtn, saveBtn, exportBtn, clearBtn;
    private LinearProgressIndicator progress;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ai_summarizer);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        inputText = findViewById(R.id.input_text);
        summaryText = findViewById(R.id.summary_text);
        bulletsText = findViewById(R.id.bullets_text);
        keyPointsText = findViewById(R.id.key_points_text);
        emptyResult = findViewById(R.id.empty_result);
        resultCard = findViewById(R.id.result_card);
        summarySection = findViewById(R.id.summary_section);
        bulletsSection = findViewById(R.id.bullets_section);
        keyPointsSection = findViewById(R.id.key_points_section);
        summarizeBtn = findViewById(R.id.summarize_btn);
        saveBtn = findViewById(R.id.save_btn);
        exportBtn = findViewById(R.id.export_btn);
        clearBtn = findViewById(R.id.clear_btn);
        progress = findViewById(R.id.progress_bar);

        vm = new ViewModelProvider(this).get(AiSummarizerViewModel.class);

        Intent intent = getIntent();
        if (intent != null && intent.hasExtra("content")) {
            String content = intent.getStringExtra("content");
            vm.setInputContent(content);
        }

        if (intent != null && intent.hasExtra("api_key")) {
            AiNotesSummarizer.DEFAULT_API_KEY = intent.getStringExtra("api_key");
        }

        vm.getInputContent().observe(this, content -> {
            if (content != null && !content.equals(inputText.getText().toString())) {
                inputText.setText(content);
            }
        });

        vm.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading != null && loading ? View.VISIBLE : View.GONE);
            summarizeBtn.setEnabled(!(loading != null && loading));
            summarizeBtn.setText(loading != null && loading ? "Summarizing..." : "Summarize with AI");
        });

        vm.getResult().observe(this, result -> {
            if (result == null) {
                resultCard.setVisibility(View.GONE);
                emptyResult.setVisibility(View.VISIBLE);
                return;
            }
            resultCard.setVisibility(View.VISIBLE);
            emptyResult.setVisibility(View.GONE);

            summaryText.setText(result.summary);
            summarySection.setVisibility(View.VISIBLE);

            StringBuilder bullets = new StringBuilder();
            for (String b : result.bulletPoints) bullets.append("• ").append(b).append("\n");
            bulletsText.setText(bullets.toString());
            bulletsSection.setVisibility(!result.bulletPoints.isEmpty() ? View.VISIBLE : View.GONE);

            StringBuilder keys = new StringBuilder();
            for (String k : result.keyPoints) keys.append("✦ ").append(k).append("\n");
            keyPointsText.setText(keys.toString());
            keyPointsSection.setVisibility(!result.keyPoints.isEmpty() ? View.VISIBLE : View.GONE);
        });

        vm.getError().observe(this, err -> {
            if (err != null) {
                Toast.makeText(this, err, Toast.LENGTH_LONG).show();
            }
        });

        vm.getSavedNoteId().observe(this, id -> {
            if (id != null) {
                Toast.makeText(this, "Summary saved to notes!", Toast.LENGTH_SHORT).show();
            }
        });

        summarizeBtn.setOnClickListener(v -> {
            String content = inputText.getText().toString().trim();
            if (content.isEmpty()) {
                Toast.makeText(this, "Enter or paste notes to summarize", Toast.LENGTH_SHORT).show();
                return;
            }
            vm.setInputContent(content);
            vm.summarize(AiNotesSummarizer.DEFAULT_API_KEY);
        });

        clearBtn.setOnClickListener(v -> {
            inputText.setText("");
            vm.setInputContent("");
            resultCard.setVisibility(View.GONE);
            emptyResult.setVisibility(View.VISIBLE);
        });

        saveBtn.setOnClickListener(v -> {
            AiNotesSummarizer.SummarizeResult r = vm.getResult().getValue();
            if (r == null) return;
            vm.saveSummary("AI Summary", "General", r);
        });

        exportBtn.setOnClickListener(v -> {
            AiNotesSummarizer.SummarizeResult r = vm.getResult().getValue();
            if (r == null) return;
            String content = inputText.getText().toString().trim();

            StringBuilder full = new StringBuilder();
            full.append("=== AI SUMMARY ===\n").append(r.summary).append("\n\n");
            full.append("=== BULLET POINTS ===\n");
            for (String b : r.bulletPoints) full.append("- ").append(b).append("\n");
            full.append("\n=== KEY POINTS ===\n");
            for (String k : r.keyPoints) full.append("- ").append(k).append("\n");
            full.append("\n\n=== ORIGINAL NOTES ===\n").append(content);

            File file = PdfHelper.generateSummaryPdf(this, "AI Summary",
                    full.toString(), "General");
            if (file != null) {
                Toast.makeText(this, "PDF exported: " + file.getName(), Toast.LENGTH_LONG).show();
            } else {
                Toast.makeText(this, "Failed to export PDF", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
