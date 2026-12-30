package com.gute.gastrovote;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RatingBar;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ReviewListActivity extends AppCompatActivity {

    private final List<Review> reviews = new ArrayList<>();
    private final List<Bar> bars = new ArrayList<>();
    private RepoReview repoReview;
    public final String STATE_MAP = "review_list_state";

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.review_list_activity);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        repoReview = new RepoReview(this);

        if (savedInstanceState != null) {
            //noinspection deprecation,unchecked
            List<Review> saved = (List<Review>) savedInstanceState.getSerializable(STATE_MAP);
            if (saved != null) {
                reviews.clear();
                reviews.addAll(saved);
            }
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

        Spinner spinFilter = findViewById(R.id.spinFilter);
        if (spinFilter != null) {
            spinFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
                @Override
                public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                    inflateReviewList();
                }

                @Override
                public void onNothingSelected(AdapterView<?> parent) {}
            });
        }
    } // END ON CREATE

    public void fillSpinFilter() {
        Spinner spinFilter = findViewById(R.id.spinFilter);
        if (spinFilter != null && bars != null) {
            int selectedPosition = spinFilter.getSelectedItemPosition();
            List<String> barNames = new ArrayList<>();
            barNames.add(getString(R.string.all_bars));
            for (Bar bar : bars) {
                barNames.add(bar.getBarName());
            }
            ArrayAdapter<String> adapter = new ArrayAdapter<>(
                    this,
                    android.R.layout.simple_spinner_item,
                    barNames
            );
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
            spinFilter.setAdapter(adapter);
            if (selectedPosition >= 0 && selectedPosition < barNames.size()) {
                spinFilter.setSelection(selectedPosition);
            }
        }
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_MAP, new ArrayList<>(reviews));
    }

    public void loadReviews() {
        RepoBar repoBar = new RepoBar(this);
        repoBar.getBars(barList -> {
            bars.clear();
            if (barList != null) {
                bars.addAll(barList);
            }
            fillSpinFilter();

            repoBar.getBarsWithReviews(barWithReviewsList -> {
                reviews.clear();
                if (barWithReviewsList != null) {
                    for (BarWithReviews bwr : barWithReviewsList) {
                        if (bwr.bar != null && bwr.reviews != null) {
                            for (Review review : bwr.reviews) {
                                review.setBarId(bwr.bar.getId());
                                reviews.add(review);
                            }
                        }
                    }
                }
                if (reviews.isEmpty()) {
                    repoReview.getReviews(reviewList -> {
                        if (reviewList != null) {
                            reviews.clear();
                            reviews.addAll(reviewList);
                        }
                        inflateReviewList();
                    });
                } else {
                    inflateReviewList();
                }
            });
        });
    }

    public void inflateReviewList() {
        LinearLayout linearLayoutReviews = findViewById(R.id.linearLayoutReviews);
        if (linearLayoutReviews == null || reviews == null) return;
        linearLayoutReviews.removeAllViews();

        Spinner spinFilter = findViewById(R.id.spinFilter);
        int selectedPosition = (spinFilter != null) ? spinFilter.getSelectedItemPosition() : 0;
        int filterBarId = -1;
        if (selectedPosition > 0 && bars != null && (selectedPosition - 1) < bars.size()) {
            filterBarId = bars.get(selectedPosition - 1).getId();
        }

        for (Review review : reviews) {
            if (filterBarId != -1 && review.getBarId() != filterBarId) {
                continue;
            }

            View cardView = getLayoutInflater().inflate(R.layout.review_list_card, linearLayoutReviews, false);

            TextView tvTitle = cardView.findViewById(R.id.tvTitle);
            TextView tvDate = cardView.findViewById(R.id.tvDate);
            TextView tvDetails = cardView.findViewById(R.id.tvDetails);
            TextView tvComment = cardView.findViewById(R.id.tvComment);
            RatingBar cardRatingBar = cardView.findViewById(R.id.cardRatingBar);
            ImageView ivMenu = cardView.findViewById(R.id.ivMenu);

            if (tvTitle != null && bars != null) {
                for (Bar bar : bars) {
                    if (bar.getId() == review.getBarId()) {
                        tvTitle.setText(bar.getBarName());
                        break;
                    }
                }
            }
            if (tvDate != null) {
                tvDate.setText(review.getDate() != null ? review.getDate() : "");
            }
            if (tvDetails != null) {
                String sizeStr = review.getSize() != null ? review.getSize() : "";
                tvDetails.setText(String.format(Locale.getDefault(), "%s · %.2f €", sizeStr, review.getFinalCost()));
            }
            if (tvComment != null) {
                String comment = review.getComment();
                tvComment.setText(comment != null && !comment.isEmpty() ? comment : getString(R.string.no_review));
            }
            if (cardRatingBar != null) {
                cardRatingBar.setRating(review.getRating());
            }

            if (ivMenu != null) {
                ivMenu.setOnClickListener(v -> {
                    PopupMenu cardMenu = new PopupMenu(this, v);

                    cardMenu.inflate(R.menu.review_card_menu);

                    // Make Remove option red text
                    Menu menu = cardMenu.getMenu();
                    MenuItem removeOpt = menu.findItem(R.id.action_remove);
                    if (removeOpt != null) {
                        SpannableString s = new SpannableString(removeOpt.getTitle());
                        s.setSpan(new ForegroundColorSpan(Color.RED), 0, s.length(), 0);
                        removeOpt.setTitle(s);
                    }

                    cardMenu.setOnMenuItemClickListener(item -> {
                        int itemId = item.getItemId();
                        if (itemId == R.id.action_edit) {
                            // Edit review action
                            gotoReview( review.getId() );
                            return true;
                        } else if (itemId == R.id.action_remove) {
                            confirmDeleteDialog(review);
                            return true;
                        }
                        return false;
                    });
                    cardMenu.show();
                });
            }

            cardView.setOnClickListener(v -> {
                // Item click action
            });

            linearLayoutReviews.addView(cardView);
        }
    }

    private void confirmDeleteDialog(Review review) {
        MaterialAlertDialogBuilder builder = new MaterialAlertDialogBuilder(this, R.style.custom_alert_dialog);
        builder.setMessage(getString(R.string.delete_review_confirm_dialog))
                .setTitle(getString(R.string.delete_review_confirm_dialog_title));

        builder.setPositiveButton(getString(R.string.remove), (dialog, id) -> {
            repoReview.deleteReview(review);
            reviews.remove(review);
            inflateReviewList();
        });

        builder.setNegativeButton(getString(R.string.cancel_lwc), (dialog, id) -> dialog.dismiss());

        AlertDialog dialog = builder.create();
        dialog.show();
    }

    public void gotoReview(long reviewId) {
        Intent intent = new Intent(this, ReviewActivity.class);
        intent.putExtra(Utils.REVIEW_KEY, reviewId);
        startActivity(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadReviews();
    }

    public void goBack() {
        setResult(RESULT_OK);
        finish();
    }
}
