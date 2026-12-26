package com.gute.gastrovote;

import android.content.Intent;
import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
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

public class FavouritesActivity extends AppCompatActivity implements BarRecyclerAdapter.ListItemClick {

    private ActivityResultLauncher<Intent> launcher;
    private HashMap<Integer, Bar> bars;
    public final String STATE_MAP = "fav_bar_map";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.favourites_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        if (savedInstanceState != null) {
            //noinspection deprecation,unchecked
            bars = (HashMap<Integer, Bar>) savedInstanceState.getSerializable(STATE_MAP);
            if (bars != null) {
                inflateBarList();
            }
        } else {
            bars = new HashMap<>();
            RepoBar repoBar = new RepoBar(this);
            repoBar.getFavoriteBars(barList -> {
                bars.clear();
                if (barList != null) {
                    for (Bar b : barList) {
                        bars.put(b.getId(), b);
                    }
                }
                inflateBarList();
            });
        }

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        toolbar.setNavigationOnClickListener(v -> goBack());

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
                });
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_MAP, bars);
    }

    public void inflateBarList() {
        if (bars == null) return;
        RecyclerView rv = findViewById(R.id.recyclerView);
        BarRecyclerAdapter adapter = new BarRecyclerAdapter(new ArrayList<>(bars.values()), this);
        rv.setAdapter(adapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshBars();
    }

    public void refreshBars() {
        RepoBar repoBar = new RepoBar(this);
        repoBar.getFavoriteBars(barList -> {
            if (bars == null) {
                bars = new HashMap<>();
            }
            bars.clear();
            if (barList != null) {
                for (Bar b : barList) {
                    bars.put(b.getId(), b);
                }
            }
            inflateBarList();
        });
    }

    public void gotoReview(int barId) {
        Intent intent = new Intent(this, BarInfoActivity.class);
        intent.putExtra(Utils.BAR_KEY, bars.get(barId));
        launcher.launch(intent);
    }

    public void goBack() {
        setResult(RESULT_OK);
        finish();
    }

    @Override
    public void onListItemClick(int position) {
        if (bars != null) {
            List<Bar> barList = new ArrayList<>(bars.values());
            if (position >= 0 && position < barList.size()) {
                Bar selectedBar = barList.get(position);
                gotoReview(selectedBar.getId());
            }
        }
    }
}
