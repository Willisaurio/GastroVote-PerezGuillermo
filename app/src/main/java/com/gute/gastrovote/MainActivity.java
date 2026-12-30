package com.gute.gastrovote;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.view.menu.MenuBuilder;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.MenuProvider;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;


public class MainActivity extends AppCompatActivity {



    // --- --- ATRIBUTES --- --- //
    private int progress;
    private int totalBars;
    private ConnectivityManager.NetworkCallback networkCallback;
    private ActivityResultLauncher<Intent> launcher;
    private RepoBar repoBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        // Initialize params
        this.progress = 0;
        this.totalBars = 0;
        repoBar = new RepoBar(this);
        // Fill database if Empty. Executed if the database contains no bars (e.g. initial launch or after migration reset)
        repoBar.getBarCount(count -> {
            if (count == 0) {
                repoBar.getDefaultBars(this, bars -> {
                    for (Bar bar : bars) {
                        repoBar.insertBar(bar);
                    }
                    RepoAchievement repoAchievement = new RepoAchievement(this);
                    repoAchievement.getDefaultAchievements(this, achievements -> {
                        for (Achievement achievement : achievements) {
                            repoAchievement.insertAchievement(achievement);
                        }
                        updateProgress();
                    });
                });
            }
        });
        // --- --- declaration IntentLauncher --- --- //
        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback<ActivityResult>() {
                    @Override
                    public void onActivityResult(ActivityResult resultado) {
                        if( resultado.getResultCode() == RESULT_OK) {
                            if (resultado.getData() != null) {
                                MainActivity.this.progress = resultado.getData().getIntExtra(Utils.PROGRESS_KEY, 0);
                                MainActivity.this.totalBars = resultado.getData().getIntExtra(Utils.BAR_NUMBER_KEY, 0);
                                PreferencesHandler.saveProgress(MainActivity.this, progress, totalBars);
                            }
                            updateUsername();
                        }
                    }
                }); // END LAUNCHER

        updateInternetConnectionStatus();


        // --- --- declaration of actionListeners --- --- //

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        addMenuProvider(new MenuProvider() {

            @SuppressLint("RestrictedApi")
            @Override
            public void onCreateMenu(@NonNull Menu menu, @NonNull MenuInflater menuInflater) {

                menuInflater.inflate(R.menu.main_activity_menubar, menu);

                if (menu instanceof MenuBuilder) {
                    MenuBuilder menuBuilder =
                            (MenuBuilder) menu;
                    //noinspection RestrictedApi
                    menuBuilder.setOptionalIconsVisible(true);
                }

            }
            @Override
            public boolean onMenuItemSelected(@NonNull MenuItem menuItem) {
                int id = menuItem.getItemId();
                if (id == R.id.my_reviews_menu_opt) {
                    gotoReviewList();
                    return true;
                } else if (id == R.id.favourites_menu_opt) {
                    gotoFavourites();
                    return true;
                } else if (id == R.id.achievements_menu_opt) {
                    gotoAchievements();
                    return true;
                } else if (id == R.id.settings_menu_opt) {
                    gotoSettings();
                    return true;
                } else if (id == R.id.about_menu_opt) {
                    gotoAbout();
                    return true;
                }


                return false;
            }

        }); // End of toolbar actionListeners

        findViewById(R.id.btGotoList).setOnClickListener(v -> gotoList());

        // --- --- END declaration of actionListeners --- --- //

        if (savedInstanceState != null) {
            progress = savedInstanceState.getInt(Utils.PROGRESS_KEY);
            totalBars = savedInstanceState.getInt(Utils.BAR_NUMBER_KEY);
        }

        updateUsername();
    } // END OF onCreate

    public void updateUsername(){// Set the text of the greeting to Hello + username with placeholders
        TextView tv = findViewById(R.id.tvTitulo);
        tv.setText(getString(R.string.saludo, PreferencesHandler.getUsername(this)));
    }


    @Override
    protected void onStart() {
        super.onStart();
        updateInternetConnectionStatus();
        registerNetworkCallback();
    }

    @Override
    protected void onResume() {
        super.onResume();
        updateProgress();
    }

    @Override
    protected void onStop() {
        super.onStop();
        unregisterNetworkCallback();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(Utils.PROGRESS_KEY, progress);
        outState.putInt(Utils.BAR_NUMBER_KEY, totalBars);
    }


    // --- --- UTILS --- --- //
    //post production fix
    private void sayShort(String s){
        Utils.sayShort(this,s);
    }
    private void sayShort(Context c, String s){
        Utils.sayShort(c,s);
    }
    private void sayLong(String s){
        Utils.sayLong(this,s);
    }
    private void sayLong(Context c, String s){
        Utils.sayLong(c,s);
    }


    // -- GOTOs menu actions -- //
    public void gotoSettings(){
        Intent intent = new Intent(this, SettingsActivity.class);
        launcher.launch(intent);
    }
    private void gotoAbout() {
        Intent intent = new Intent(this, AboutActivity.class);
        startActivity(intent);
    }
    public void gotoList(){

        Intent intent = new Intent(this, BarListActivity.class);
        launcher.launch(intent);
    }
    public void gotoReviewList(){
        Intent intent = new Intent(this, ReviewListActivity.class);
        startActivity(intent);
    }
    public void gotoFavourites(){
        Intent intent = new Intent(this, FavouritesActivity.class);
        startActivity(intent);
    }
    public void gotoAchievements(){
        Intent intent = new Intent(this, AchievementsActivity.class);
        startActivity(intent);
    }
    public void updateProgress(){
        // get done bars count from DB asynchronously
        repoBar.getDoneBarsCount(doneBarsCount -> {
            progress = doneBarsCount;
            repoBar.getBarCount(barCount -> {
                totalBars = barCount;
                PreferencesHandler.saveProgress(this, progress, totalBars);

                // update views on main thread after retrieving count from DB
                ProgressBar p = findViewById(R.id.progressBar);
                if (p != null) {
                    p.setMax(this.totalBars);
                    p.setProgress(this.progress);
                }
                TextView tv = findViewById(R.id.tvProgress);
                if (tv != null) {
                    tv.setText(getString(R.string.progress_message, this.progress, this.totalBars));
                }
                PreferencesHandler.saveProgress(this, progress, totalBars);
            });
        });
    }



    // --- --- END UTILS --- --- //


    // NETWORK UTILITIES
    private void updateInternetConnectionStatus() {

        // check if there is connection to the internet and what type is it
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        TextView tvConnInfo = findViewById(R.id.tvConnectionInfo);
        boolean connected = false;
        if (Utils.isOnline(this) && cm != null) {
            Network network = cm.getActiveNetwork();
            if (network != null) {
                NetworkCapabilities capabilities = cm.getNetworkCapabilities(network);
                if (capabilities != null) {
                    if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                        tvConnInfo.setText(getString(R.string.conn_info_WiFi));
                        connected = true;
                    } else if (capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR)) {
                        tvConnInfo.setText(getString(R.string.conn_info_mobile));
                        connected = true;
                    }
                }
            }
        }
        if (!connected) {
            tvConnInfo.setText(getString(R.string.conn_info_noConn));
        }
    }
    private void registerNetworkCallback() {
        ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
        if (cm != null && networkCallback == null) {
            networkCallback = new ConnectivityManager.NetworkCallback() {
                @Override
                public void onAvailable(@NonNull Network network) {
                    runOnUiThread(() -> updateInternetConnectionStatus());
                }

                @Override
                public void onLost(@NonNull Network network) {
                    runOnUiThread(() -> updateInternetConnectionStatus());
                }

                @Override
                public void onCapabilitiesChanged(@NonNull Network network, @NonNull NetworkCapabilities networkCapabilities) {
                    runOnUiThread(() -> updateInternetConnectionStatus());
                }
            };
            cm.registerDefaultNetworkCallback(networkCallback);
        }
    }

    private void unregisterNetworkCallback() {
        if (networkCallback != null) {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null) {
                cm.unregisterNetworkCallback(networkCallback);
            }
            networkCallback = null;
        }
    }
}

