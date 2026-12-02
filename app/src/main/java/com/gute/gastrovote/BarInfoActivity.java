package com.gute.gastrovote;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class BarInfoActivity extends AppCompatActivity {

    @SuppressLint("DefaultLocale")
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.bar_info_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });
        // handle navigation on back pressed or navigation icon pressed (toolbar)
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> goBack());

        // register callback to go back to previous activity
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });

        // Capture Intent's bar and apply its values to UI displays
        this.bar = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            bar = getIntent().getSerializableExtra("bar", Bar.class);
        } else {
            //noinspection deprecation
            bar = (Bar) getIntent().getSerializableExtra("bar");
        }
        this.progress = getIntent().getIntExtra(Utils.PROGRESS_KEY, 0);
        // Apply bar values to UI displays
        updateBarCardUi();

        // declare launcher for review activity
        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(),
                new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult resultado) {

                        if (resultado.getResultCode() == RESULT_OK && null != resultado.getData()) {
                            if (resultado.getData().getSerializableExtra(Utils.BAR_KEY) != null) {
                                TextView tv = findViewById(R.id.tvReview);
                                Bar bar = (Bar) resultado.getData().getSerializableExtra(Utils.BAR_KEY);
                                assert bar != null;
                                tv.setText(bar.getReview());
                            }
                            if (resultado.getData().getBooleanExtra(Utils.MADE_REVIEW_KEY, false)) {
                                bar.setDone(true);
                                updateBarCardUi();
                            }
                        }

                    }
                });


        // Review Button ActionListener
        findViewById(R.id.btReview).setOnClickListener(v -> gotoReview());
        findViewById(R.id.ivFavorite).setOnClickListener(v -> swFav());

        // TODO add actionlistener for explicit intents

        // Review Button ActionListener
        findViewById(R.id.btReview).setOnClickListener(v -> {
            Intent intent = new Intent(this, ReviewActivity.class);
            intent.putExtra(Utils.BAR_KEY, this.bar);
            launcher.launch(intent);
        });


    } // END ON CREATE





    private ActivityResultLauncher<Intent> launcher;
    private Bar bar;
    private int progress;

    // go back (from utils)
    public void goBack(){
        finish();
    }

    // Goto review
    public void gotoReview(){
        Intent intent = new Intent(this, ReviewActivity.class);
        intent.putExtra(Utils.BAR_KEY, bar);
        intent.putExtra(Utils.PROGRESS_KEY, progress);
        launcher.launch(intent);
    }

    @SuppressLint("DefaultLocale")
    public void updateBarCardUi(){
        if (bar != null) {
            TextView tvTitle = findViewById(R.id.tvTitle), tvSubtitle = findViewById(R.id.tvSubtitle), tvPrice = findViewById(R.id.tvPrice), tvBarAddress = findViewById(R.id.tvBarAddress), tvBarPhone = findViewById(R.id.tvBarPhone);
            ImageView ivFavorite = findViewById(R.id.ivFavorite), ivDone = findViewById(R.id.ivDone);
            RatingBar cardRatingBar = findViewById(R.id.cardRatingBar);
            if (tvTitle != null) {
                tvTitle.setText(bar.getTapaName());
            }
            if (tvSubtitle != null) {
                tvSubtitle.setText(bar.getTapaDesc());
            }
            if (tvPrice != null) {
                tvPrice.setText(String.format("%.2f", bar.getPrecio()));
            }
            if (ivFavorite != null) {
                ivFavorite.setImageResource(bar.isFav() ? R.drawable.ic_heart : R.drawable.ic_heart_grayscale);
            }
            if (ivDone != null) {
                ivDone.setVisibility(bar.isDone() ? View.VISIBLE : View.INVISIBLE);
            }
            if (cardRatingBar != null) {
                cardRatingBar.setRating(bar.getRating());
            }
            if (tvBarAddress != null) {
                tvBarAddress.setText(bar.getBarName());
            }
            if (tvBarPhone != null) {
                tvBarPhone.setText(bar.getTelf());
            }
        }
    }
    public void swFav(){
        bar.setFav(!bar.isFav());
        updateBarCardUi();
    }
}
