package com.gute.gastrovote;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.cardview.widget.CardView;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class AchievementsActivity extends AppCompatActivity {

    private List<Achievement> achievements;
    private RepoAchievement repoAchievement;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.achievements_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repoAchievement = new RepoAchievement(this);
        achievements = new ArrayList<>();

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> goBack());

        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        loadAchievements();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadAchievements();
    }

    public void loadAchievements() {
        repoAchievement.getAchievements(list -> {
            achievements.clear();
            if (list != null) {
                achievements.addAll(list);
            }
            inflateAchievements();
        });
    }

    public void inflateAchievements() {
        GridLayout gridLayout = findViewById(R.id.gridLayoutAchievements);
        TextView tvHeader = findViewById(R.id.tvAchievementHeader);
        if (gridLayout == null) return;
        gridLayout.removeAllViews();

        long completedCount = achievements.stream().filter(Achievement::isCompleted).count();

        if (tvHeader != null) {
            tvHeader.setText(String.format(Locale.getDefault(), "%d de %d conseguidos", completedCount, achievements.size()));
        }

        for (Achievement ach : achievements) {
            View cardView = getLayoutInflater().inflate(R.layout.achievement_grid_card, gridLayout, false);

            CardView card = cardView.findViewById(R.id.cardAchievement);
            TextView tvName = cardView.findViewById(R.id.tvAchievementName);
            TextView tvDesc = cardView.findViewById(R.id.tvAchievementDesc);
            TextView tvDate = cardView.findViewById(R.id.tvAchievementDate);
            ImageView ivIcon = cardView.findViewById(R.id.ivAchievementIcon);

            if (tvName != null) tvName.setText(ach.getName());
            if (tvDesc != null) tvDesc.setText(ach.getDescription());

            if (ach.isCompleted()) {
                if (tvDate != null) {
                    tvDate.setText(Utils.formatDateSQLtoEU(ach.getDate()));
                    tvDate.setTextColor(Color.parseColor("#2E7D32")); // Green
                }
                if (card != null) {
                    card.setCardBackgroundColor(Color.WHITE);
                }
                if (ivIcon != null) {
                    ivIcon.setImageResource(R.drawable.check_ic);
                }
            } else {
                if (tvDate != null) {
                    //noinspection HardcodedText
                    tvDate.setText("Pendiente");
                    tvDate.setTextColor(Color.GRAY);
                }
                if (card != null) {
                    card.setCardBackgroundColor(Color.parseColor("#EAEAEA")); // Light gray
                }
                if (ivIcon != null) {
                    ivIcon.setImageResource(R.drawable.info_ic);
                }
            }

            gridLayout.addView(cardView);
        }
    }

    public void goBack() {
        setResult(RESULT_OK);
        finish();
    }
}
