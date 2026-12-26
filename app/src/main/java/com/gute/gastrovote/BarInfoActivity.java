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

        // Capture Intent's bar and apply its values to UI displays
        this.bar = null;

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            bar = getIntent().getSerializableExtra("bar", Bar.class);
        } else {
            //noinspection deprecation
            bar = (Bar) getIntent().getSerializableExtra("bar");
        }
        if (this.bar == null) {
            finish();
            return;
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

        // ACTION LISTENERS
        Button btCall = findViewById(R.id.btCall), btWeb = findViewById(R.id.btWeb), btGeo = findViewById(R.id.btGeo), btShare = findViewById(R.id.btShare);

        if (!this.bar.getTelf().isEmpty()){
            btCall.setOnClickListener(BarInfoActivity.this::actionDial);
        } else {
            btCall.setOnClickListener(v -> Utils.sayShort(this,getResources().getString(R.string.not_available)));
        }
        // check internet to enable or disable web button
        if (!Utils.isOnline(this)) {
            // disable btWeb if not online
            btWeb.setEnabled(false);
        } else if (this.bar.getWeb().isEmpty()) {
            btWeb.setOnClickListener(v -> Utils.sayShort(this,getResources().getString(R.string.not_available)));
        } else{
                btWeb.setOnClickListener(BarInfoActivity.this::actionWeb);
        }

        if (!this.bar.getGeo().isEmpty()) {
            btGeo.setOnClickListener(BarInfoActivity.this::actionGeo);
        } else {
            btGeo.setOnClickListener(v -> Utils.sayShort(this,getResources().getString(R.string.not_available)));
        }
        btShare.setOnClickListener(BarInfoActivity.this::actionShare);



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
        intent.putExtra(Utils.BAR_KEY, bar);
        intent.putExtra(Utils.PROGRESS_KEY, progress);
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
        }
    }
    public void swFav(){
        bar.setFav(!bar.isFav());
        updateBarCardUi();
        new RepoBar(this).updateBar(bar);
    }

    // --- explicit intents' gotos --- //
    public void actionDial(View v){
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(bar.getTelfUri());
        startActivity(intent);
    }
    public void actionWeb(View v){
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
