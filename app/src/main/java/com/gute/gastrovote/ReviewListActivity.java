package com.gute.gastrovote;

import android.graphics.Color;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.style.ForegroundColorSpan;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class ReviewListActivity extends AppCompatActivity {

    private List<Review> reviews;
    private RepoReview repoReview;
    private final Map<Integer, String> barNames = new HashMap<>();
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
        reviews = new ArrayList<>();

        if (savedInstanceState != null) {
            //noinspection deprecation,unchecked
            reviews = (List<Review>) savedInstanceState.getSerializable(STATE_MAP);
            if (reviews == null) {
                reviews = new ArrayList<>();
            }
            inflateReviewList();
        } else {
            loadReviews();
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
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putSerializable(STATE_MAP, new ArrayList<>(reviews));
    }

    public void loadReviews() {
        RepoBar repoBar = new RepoBar(this);
        repoBar.getBarsWithReviews(barWithReviewsList -> {
            reviews.clear();
            barNames.clear();
            if (barWithReviewsList != null) {
                for (BarWithReviews bwr : barWithReviewsList) {
                    if (bwr.bar != null) {
                        String barName = bwr.bar.getBarName();
                        barNames.put(bwr.bar.getId(), barName != null ? barName : "Bar #" + bwr.bar.getId());
                        if (bwr.reviews != null) {
                            for (Review review : bwr.reviews) {
                                review.setBarId(bwr.bar.getId());
                                reviews.add(review);
                            }
                        }
                    }
                }
            }
            if (reviews.isEmpty()) {
                repoReview.getReviews(reviewList -> {
                    if (reviewList != null) {
                        reviews.addAll(reviewList);
                    }
                    inflateReviewList();
                });
            } else {
                inflateReviewList();
            }
        });
    }

    public void inflateReviewList() {
        LinearLayout linearLayoutReviews = findViewById(R.id.linearLayoutReviews);
        if (linearLayoutReviews == null || reviews == null) return;
        linearLayoutReviews.removeAllViews();

        int position = 0;
        for (Review review : reviews) {
            final int currentPosition = position++;

            View cardView = getLayoutInflater().inflate(R.layout.review_list_card, linearLayoutReviews, false);

            TextView tvTitle = cardView.findViewById(R.id.tvTitle);
            TextView tvDate = cardView.findViewById(R.id.tvDate);
            TextView tvDetails = cardView.findViewById(R.id.tvDetails);
            TextView tvComment = cardView.findViewById(R.id.tvComment);
            RatingBar cardRatingBar = cardView.findViewById(R.id.cardRatingBar);
            ImageView ivMenu = cardView.findViewById(R.id.ivMenu);

            if (tvTitle != null) {
                String barName = barNames.get(review.getBarId());
                if (barName == null || barName.isEmpty()) {
                    barName = String.format(Locale.getDefault(), "Bar #%d", review.getBarId());
                }
                tvTitle.setText(barName);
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
                    PopupMenu popup = new PopupMenu(this, v);
                    popup.inflate(R.menu.review_card_menu);

                    // Make Remove option red text
                    Menu menu = popup.getMenu();
                    MenuItem removeOpt = menu.findItem(R.id.action_remove);
                    if (removeOpt != null) {
                        SpannableString s = new SpannableString(removeOpt.getTitle());
                        s.setSpan(new ForegroundColorSpan(Color.RED), 0, s.length(), 0);
                        removeOpt.setTitle(s);
                    }

                    popup.setOnMenuItemClickListener(item -> {
                        int itemId = item.getItemId();
                        if (itemId == R.id.action_edit) {
                            // Edit review action
                            return true;
                        } else if (itemId == R.id.action_remove) {
                            repoReview.deleteReview(review);
                            reviews.remove(currentPosition);
                            inflateReviewList();
                            return true;
                        }
                        return false;
                    });
                    popup.show();
                });
            }

            cardView.setOnClickListener(v -> {
                // Item click action
            });

            linearLayoutReviews.addView(cardView);
        }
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
