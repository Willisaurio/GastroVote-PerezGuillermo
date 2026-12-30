package com.gute.gastrovote;

import android.annotation.SuppressLint;
import android.content.Intent;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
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

        // get bar ID from intent and get bar from database
        int barId = getIntent().getIntExtra(Utils.BAR_KEY, 0);
        // PLACEHOLDER BAR While DB loads the actual bar. THIS ACTUALLY WORKS, AND CRASHES IF REMOVED
        this.bar = new Bar(0,"", "", "", 0.0, false, 0.0f, "", "", "");
        new RepoBar(this).getBarById(barId, bar -> {
            this.bar = bar;
            updateBarCardUi();
        });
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
                            Bar returnedBar;
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                returnedBar = resultado.getData().getSerializableExtra(Utils.BAR_KEY, Bar.class);
                            } else {
                                //noinspection deprecation
                                returnedBar = (Bar) resultado.getData().getSerializableExtra(Utils.BAR_KEY);
                            }
                            bar = returnedBar;
                            updateBarCardUi();
                        }

                    }
                });


        // Review Button ActionListener
        findViewById(R.id.btReview).setOnClickListener(v -> gotoReview());
        findViewById(R.id.ivFavorite).setOnClickListener(v -> swFav());

    } // END ON CREATE



    private ActivityResultLauncher<Intent> launcher;
    private Bar bar;
    private int progress;

    // go back (from utils)
    public void goBack(){
        Intent intent = new Intent();
        intent.putExtra(Utils.BAR_KEY, bar);
        setResult(RESULT_OK, intent);
        finish();
    }

    // Goto review
    public void gotoReview(){
        Intent intent = new Intent(this, ReviewActivity.class);
        intent.putExtra(Utils.BAR_KEY, bar.getId());
        launcher.launch(intent);
    }

    @SuppressLint("DefaultLocale")
    public void updateBarCardUi(){
        if (this.bar != null) {
            TextView tvTitle = findViewById(R.id.tvTitle), tvSubtitle = findViewById(R.id.tvSubtitle),
                    tvPrice = findViewById(R.id.tvPrice), tvBarAddress = findViewById(R.id.tvBarAddress),
                    tvBarPhone = findViewById(R.id.tvBarPhone), tvReview = findViewById(R.id.tvReview);
            ImageView ivFavorite = findViewById(R.id.ivFavorite), ivDone = findViewById(R.id.ivDone);
            RatingBar cardRatingBar = findViewById(R.id.cardRatingBar);
            Button btCall = findViewById(R.id.btCall), btWeb = findViewById(R.id.btWeb),
                    btGeo = findViewById(R.id.btGeo), btShare = findViewById(R.id.btShare);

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
            if (tvReview != null) {
                if (bar.getReview() != null && !bar.getReview().isEmpty()) {
                    tvReview.setText(bar.getReview());
                } else {
                    tvReview.setText(R.string.no_review);
                }
            }

            if (btCall != null) {
                boolean hasTelf = bar.getTelf() != null && !bar.getTelf().isBlank();
                btCall.setEnabled(hasTelf);
                if (hasTelf) {
                    btCall.setOnClickListener(BarInfoActivity.this::actionDial);
                }
            }
            if (btWeb != null) {
                boolean hasWeb = Utils.isOnline(this) && bar.getWeb() != null && !bar.getWeb().isBlank();
                btWeb.setEnabled(hasWeb);
                if (hasWeb) {
                    btWeb.setOnClickListener(BarInfoActivity.this::actionWeb);
                }
            }
            if (btGeo != null) {
                boolean hasGeo = bar.getGeo() != null && !bar.getGeo().isBlank();
                btGeo.setEnabled(hasGeo);
                if (hasGeo) {
                    btGeo.setOnClickListener(BarInfoActivity.this::actionGeo);
                }
            }
            if (btShare != null) {
                btShare.setOnClickListener(BarInfoActivity.this::actionShare);
            }
        }
    }
    public void swFav(){
        bar.setFav(!bar.isFav());
        updateBarCardUi();
        RepoBar repoBar = new RepoBar(this);
        repoBar.updateBar(bar);
        // achievements
        RepoAchievement repoAch = new RepoAchievement(this);
        repoBar.getFavoriteBars(listaBars -> {
            if (listaBars.size() >= 3) repoAch.completeAchievement(Utils.ACH_ID_3_FAV_BARS);
        });
    }

    // --- explicit intents' gotos --- //
    public void actionDial(View v){
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(bar.getTelfUri());
        startActivity(intent);
    }
    public void actionWeb(View v){
        new RepoAchievement(this).completeAchievement(Utils.ACH_ID_RESEARCHER);
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(bar.getWebUri());
        startActivity(intent);
    }
    public void actionGeo(View v){
        Intent intent = new Intent(Intent.ACTION_VIEW);
        intent.setData(bar.getGeoUri());
        startActivity(intent);
    }
    public void actionShare(View v){
        if (bar.getReview().isEmpty()){return;} // check if review exists
        String text = getResources().getString(R.string.share_text, bar.getTapaName(), bar.getBarName(), getResources().getString(R.string.app_name));
        Intent intent = new Intent(Intent.ACTION_SEND);
        intent.setType("text/plain");
        intent.putExtra(Intent.EXTRA_TEXT, text);
        startActivity(Intent.createChooser(intent, getResources().getString(R.string.shareUppercase)));
    }
}
