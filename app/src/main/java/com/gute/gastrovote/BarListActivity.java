package com.gute.gastrovote;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class BarListActivity extends AppCompatActivity implements BarRecyclerAdapter.ListItemClick {

    private ActivityResultLauncher<Intent> launcher;

    private int barNumber;
    private HashMap<Integer, Bar> bars;
    public final String STATE_MAP = "bar_map";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.bar_list_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            // Restore the HashMap from the bundle
            //noinspection deprecation,unchecked
            bars = (HashMap<Integer, Bar>) savedInstanceState.getSerializable(STATE_MAP);
            if (bars != null) {
                barNumber = bars.size();
                inflateBarList();
            }
        } else {
            bars = new HashMap<>();
            Repo repo = new Repo(this);
            repo.getBars(barList -> {
                bars.clear();
                if (barList != null) {
                    for (Bar b : barList) {
                        bars.put(b.getId(), b);
                    }
                }
                barNumber = bars.size();
                inflateBarList();
            });
        }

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

        launcher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), resultado -> {
                    if (resultado.getResultCode() == RESULT_OK) {
                        refreshBars();
                    }
                }); // END LAUNCHER


    }// END ON CREATE


    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_MAP, bars);
    }

/* LEGACY: Bar List inflated instead RecyclerView. Restore if RecycledView causes problems
    public void inflateBarList(){
        // INFLATER
        LinearLayout linearLayoutBars = findViewById(R.id.linearLayoutBars);
        if (linearLayoutBars != null && bars != null) {
            linearLayoutBars.removeAllViews();
            for (Bar bar : bars.values()) {
                View cardView = getLayoutInflater().inflate(R.layout.bar_list_card, linearLayoutBars, false);

                TextView tvTitle = cardView.findViewById(R.id.tvTitle);
                ImageView ivFavorite = cardView.findViewById(R.id.ivFavorite);
                ImageView ivDone = cardView.findViewById(R.id.ivDone);
                TextView tvSubtitle = cardView.findViewById(R.id.tvSubtitle);

                if (tvTitle != null) {
                    tvTitle.setText(bar.getBarName());
                }
                if (tvSubtitle != null) {
                    tvSubtitle.setText(bar.getTapaName());
                }
                if (ivFavorite != null) {
                    ivFavorite.setImageResource(bar.isFav() ? R.drawable.ic_heart : R.drawable.ic_heart_grayscale);
                }
                if (ivDone != null) {
                    ivDone.setVisibility(bar.isDone() ? View.VISIBLE : View.INVISIBLE);
                }
                // add an actionlistener to the whole card
                cardView.setOnClickListener(v -> gotoReview(bar.getId()));
                linearLayoutBars.addView(cardView);
            }
        }
    }
*/
    public void inflateBarList(boolean useRecycler){

    }

    public void inflateBarList(){
        if (bars == null) return;
        RecyclerView rv = findViewById(R.id.recyclerView);
        BarRecyclerAdapter adapter = new BarRecyclerAdapter(new ArrayList<>(bars.values()), this);
        rv.setAdapter(adapter);
    }

// --- --- GOTOs --- --- //
    @Override
    protected void onResume() {
        super.onResume();
        refreshBars();
    }

    public void refreshBars() {
        Repo repo = new Repo(this);
        repo.getBars(barList -> {
            if (bars == null) {
                bars = new HashMap<>();
            }
            bars.clear();
            if (barList != null) {
                for (Bar b : barList) {
                    bars.put(b.getId(), b);
                }
            }
            barNumber = bars.size();
            inflateBarList();
        });
    }

    public void gotoReview(int barId){
        // Get clicked bar and send it to BarInfoActivity
        Intent intent = new Intent(this, BarInfoActivity.class);
        intent.putExtra(Utils.BAR_KEY, bars.get(barId));
        intent.putExtra(Utils.PROGRESS_KEY, countBars());
        launcher.launch(intent);
    }
    public void goBack(){
        Intent infoCarrier = new Intent();
        int doneBars = countBars();
        infoCarrier.putExtra(Utils.BAR_NUMBER_KEY, barNumber);
        infoCarrier.putExtra(Utils.PROGRESS_KEY, doneBars);
        setResult(RESULT_OK, infoCarrier);
        finish();

    }

    private int countBars(){
        int doneBars=0;
        for (Bar bar : this.bars.values()) {
            if (bar.isDone()) {
                doneBars++;
            }
        }
        return doneBars;
    }

    @Override
    public void onListItemClick(int position) {
        // Get clicked bar and send it to BarInfoActivity
        if (bars != null) {
            List<Bar> barList = new ArrayList<>(bars.values());
            if (position >= 0 && position < barList.size()) {
                Bar selectedBar = barList.get(position);
                gotoReview(selectedBar.getId());
            }
        }
    }
}
