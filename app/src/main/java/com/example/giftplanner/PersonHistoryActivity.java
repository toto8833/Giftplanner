package com.example.giftplanner;

import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.ListView;
import android.widget.RatingBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.List;

public class PersonHistoryActivity extends AppCompatActivity {

    AppDatabase db;
    String personName;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_person_history);

        db = AppDatabase.getInstance(this);
        personName = getIntent().getStringExtra("personName");
        if (personName == null) personName = "Unknown";

        ((TextView) findViewById(R.id.tvHistoryPersonName)).setText(personName);
        loadHistory();
    }

    void loadHistory() {
        List<Gift> gifts = db.giftDao().getByPerson(personName);

        // Sort: most recent first (by eventDate string desc)
        gifts.sort((a, b) -> b.eventDate.compareTo(a.eventDate));

        // Stats
        int total = gifts.size();
        double spent = gifts.stream()
                .filter(g -> g.purchased)
                .mapToDouble(g -> g.budget)
                .sum();

        ((TextView) findViewById(R.id.tvStatTotal)).setText(String.valueOf(total));
        ((TextView) findViewById(R.id.tvStatSpent)).setText("Rs." + (int) spent);
        ((TextView) findViewById(R.id.tvHistorySubtitle))
                .setText(total + " gift" + (total == 1 ? "" : "s") + " recorded");
        ((TextView) findViewById(R.id.tvTotalGiven))
                .setText("Rs." + (int) spent + "\ntotal spent");

        ListView list = findViewById(R.id.listGiftHistory);

        // Empty state
        if (gifts.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("No gifts recorded for " + personName + " yet.\n\nGo back and add a gift for them!");
            empty.setTextColor(0xFF9E9E9E);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(48, 80, 48, 48);
            ((ViewGroup) list.getParent()).addView(empty);
            list.setEmptyView(empty);
        }

        list.setAdapter(new BaseAdapter() {
            @Override public int getCount() { return gifts.size(); }
            @Override public Object getItem(int i) { return gifts.get(i); }
            @Override public long getItemId(int i) { return gifts.get(i).id; }

            @Override
            public View getView(int pos, View cv, ViewGroup parent) {
                if (cv == null) {
                    cv = LayoutInflater.from(PersonHistoryActivity.this)
                            .inflate(R.layout.item_history_card, parent, false);
                }
                Gift g = gifts.get(pos);

                ((TextView) cv.findViewById(R.id.tvHistoryItemName)).setText(g.itemName);
                ((TextView) cv.findViewById(R.id.tvHistoryOccasion))
                        .setText(g.occasion + "  \u00B7  " + g.category);
                ((TextView) cv.findViewById(R.id.tvHistoryDate)).setText(g.eventDate);
                ((TextView) cv.findViewById(R.id.tvHistoryBudget)).setText("Rs." + (int) g.budget);
                ((RatingBar) cv.findViewById(R.id.ratingHistory)).setRating(g.rating);

                // Status label
                TextView tvStatus = cv.findViewById(R.id.tvHistoryStatus);
                if (g.purchased) {
                    tvStatus.setText("Purchased");
                    tvStatus.setTextColor(0xFF2E7D32);
                } else {
                    long days = CountdownHelper.getDaysUntil(g.eventDate);
                    tvStatus.setText(CountdownHelper.getLabel(days));
                    tvStatus.setTextColor(CountdownHelper.getBadgeColor(days));
                }

                // Dot color by occasion
                View dot = cv.findViewById(R.id.viewDot);
                switch (g.occasion != null ? g.occasion : "") {
                    case "Birthday":    dot.setBackgroundColor(0xFFAD1457); break;
                    case "Anniversary": dot.setBackgroundColor(0xFF6A1B9A); break;
                    case "Festival":    dot.setBackgroundColor(0xFFE65100); break;
                    case "Wedding":     dot.setBackgroundColor(0xFF00695C); break;
                    default:            dot.setBackgroundColor(0xFF546E7A);
                }

                return cv;
            }
        });
    }
}
