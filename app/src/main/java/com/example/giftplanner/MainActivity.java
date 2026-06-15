package com.example.giftplanner;

import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.ContextMenu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.stream.Collectors;

public class MainActivity extends AppCompatActivity {

    ListView listView;
    Spinner spinnerFilter;
    AppDatabase db;
    List<Gift> giftList = new ArrayList<>();
    GiftCardAdapter adapter;

    final String[] filterOptions = {
            "All Gifts", "Pending", "Purchased", "Wishlisted",
            "Birthday", "Anniversary", "Festival", "Wedding"
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        db = AppDatabase.getInstance(this);
        listView      = findViewById(R.id.listViewGifts);
        spinnerFilter = findViewById(R.id.spinnerFilter);

        // Greeting
        SharedPreferences prefs = getSharedPreferences("GiftPlannerPrefs", MODE_PRIVATE);
        String fullName  = prefs.getString("loggedInName", "there");
        String firstName = fullName.contains(" ") ? fullName.split(" ")[0] : fullName;
        int hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        String greet = hour < 12 ? "Good morning" : hour < 17 ? "Good afternoon" : "Good evening";
        ((TextView) findViewById(R.id.tvGreeting)).setText(greet + ", " + firstName + "!");

        // Filter spinner
        spinnerFilter.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, filterOptions));
        spinnerFilter.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> p, View v, int pos, long id) {
                applyFilter(filterOptions[pos]);
            }
            @Override public void onNothingSelected(AdapterView<?> p) {}
        });

        registerForContextMenu(listView);

        // Popup menu
        findViewById(R.id.btnTopMenu).setOnClickListener(v -> {
            PopupMenu popup = new PopupMenu(this, v);
            popup.getMenu().add(0, 1, 0, "View Wishlist");
            popup.getMenu().add(0, 2, 0, "People & History");
            popup.getMenu().add(0, 3, 0, "Budget Summary");

            android.view.SubMenu sortMenu = popup.getMenu().addSubMenu("Sort By");
            sortMenu.add(0, 10, 0, "Event date (nearest first)");
            sortMenu.add(0, 11, 0, "Person name (A-Z)");
            sortMenu.add(0, 12, 0, "Budget (high to low)");

            android.view.SubMenu filterMenu = popup.getMenu().addSubMenu("Filter By Occasion");
            filterMenu.add(0, 20, 0, "Birthday");
            filterMenu.add(0, 21, 0, "Anniversary");
            filterMenu.add(0, 22, 0, "Festival");
            filterMenu.add(0, 23, 0, "Wedding");

            popup.getMenu().add(0, 99, 0, "Logout");

            popup.setOnMenuItemClickListener(item -> {
                int id2 = item.getItemId();
                if      (id2 == 1)  startActivity(new Intent(this, WishlistActivity.class));
                else if (id2 == 2)  startActivity(new Intent(this, PeopleActivity.class));
                else if (id2 == 3)  showBudgetSummary();
                else if (id2 == 10) { giftList.sort((a, b) -> a.eventDate.compareTo(b.eventDate)); refreshList(); }
                else if (id2 == 11) { giftList.sort((a, b) -> a.personName.compareTo(b.personName)); refreshList(); }
                else if (id2 == 12) { giftList.sort((a, b) -> Double.compare(b.budget, a.budget)); refreshList(); }
                else if (id2 == 20) applyFilter("Birthday");
                else if (id2 == 21) applyFilter("Anniversary");
                else if (id2 == 22) applyFilter("Festival");
                else if (id2 == 23) applyFilter("Wedding");
                else if (id2 == 99) logout();
                return true;
            });
            popup.show();
        });

        findViewById(R.id.btnAddGift).setOnClickListener(v ->
                startActivity(new Intent(this, AddGiftActivity.class)));
        findViewById(R.id.btnWishlist).setOnClickListener(v ->
                startActivity(new Intent(this, WishlistActivity.class)));
        findViewById(R.id.btnPeople).setOnClickListener(v ->
                startActivity(new Intent(this, PeopleActivity.class)));

        loadGifts();
    }

    void applyFilter(String filter) {
        switch (filter) {
            case "Pending":
                giftList = db.giftDao().getPending(); break;
            case "Purchased":
                giftList = db.giftDao().getAll().stream()
                        .filter(g -> g.purchased).collect(Collectors.toList()); break;
            case "Wishlisted":
                giftList = db.giftDao().getWishlist(); break;
            case "Birthday": case "Anniversary": case "Festival": case "Wedding":
                giftList = db.giftDao().getByOccasion(filter); break;
            default:
                giftList = db.giftDao().getAll();
        }
        refreshList();
    }

    void loadGifts() {
        giftList = db.giftDao().getAll();
        refreshList();
    }

    void refreshList() {
        List<Gift> all = db.giftDao().getAll();

        int wishlistCount  = db.wishlistDao().getAll().size();
        long upcoming      = all.stream().filter(g -> !g.purchased).count();
        double totalSpent  = all.stream().filter(g -> g.purchased)
                .mapToDouble(g -> g.budget).sum();
        double totalBudget = all.stream().mapToDouble(g -> g.budget).sum();

        ((TextView) findViewById(R.id.tvStatUpcoming)).setText(String.valueOf(upcoming));
        ((TextView) findViewById(R.id.tvStatWishlist)).setText(String.valueOf(wishlistCount));
        ((TextView) findViewById(R.id.tvStatBudget)).setText("Rs." + (int) totalSpent);

        String today = new java.text.SimpleDateFormat("EEE, dd MMM yyyy",
                java.util.Locale.getDefault()).format(new java.util.Date());
        ((TextView) findViewById(R.id.tvTodayDate)).setText(today);

        TextView tvPercent = findViewById(R.id.tvBudgetPercent);
        TextView tvSpent   = findViewById(R.id.tvBudgetSpent);
        TextView tvTotal   = findViewById(R.id.tvBudgetTotal);
        View progressBar   = findViewById(R.id.viewProgressBar);

        tvSpent.setText("Spent: Rs." + (int) totalSpent);
        tvTotal.setText("Total: Rs." + (int) totalBudget);

        if (totalBudget > 0) {
            int percent = (int) ((totalSpent / totalBudget) * 100);
            tvPercent.setText(percent + "%");
            progressBar.post(() -> {
                int parentWidth = ((View) progressBar.getParent()).getWidth();
                int barWidth    = (int) (parentWidth * totalSpent / totalBudget);
                android.view.ViewGroup.LayoutParams params = progressBar.getLayoutParams();
                params.width = Math.min(barWidth, parentWidth);
                progressBar.setLayoutParams(params);
                if (percent < 70)      progressBar.setBackgroundColor(0xFF4CAF50);
                else if (percent < 90) progressBar.setBackgroundColor(0xFFE8773A);
                else                   progressBar.setBackgroundColor(0xFFE53935);
            });
        } else {
            tvPercent.setText("0%");
            android.view.ViewGroup.LayoutParams params = progressBar.getLayoutParams();
            params.width = 0;
            progressBar.setLayoutParams(params);
        }

        View emptyState = findViewById(R.id.layoutEmptyState);
        if (emptyState != null) {
            emptyState.setVisibility(giftList.isEmpty() ? View.VISIBLE : View.GONE);
        }

        adapter = new GiftCardAdapter(this, giftList, this::loadGifts);
        listView.setAdapter(adapter);
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo menuInfo) {
        super.onCreateContextMenu(menu, v, menuInfo);
        menu.setHeaderTitle("Gift Options");
        menu.add(0, 1, 0, "✏️  Edit this gift");
        menu.add(0, 2, 0, "⭐  Add / Remove from wishlist");
        menu.add(0, 3, 0, "🗑️  Delete gift");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null || info.position >= giftList.size()) return false;
        Gift g = giftList.get(info.position);

        if (item.getItemId() == 1) {
            // Edit
            Intent intent = new Intent(this, AddGiftActivity.class);
            intent.putExtra("giftId", g.id);
            startActivity(intent);

        } else if (item.getItemId() == 2) {
            // Toggle wishlist
            g.wishlisted = !g.wishlisted;
            db.giftDao().update(g);

            if (g.wishlisted) {
                // ADD — insert into wishlist table if not already there
                List<WishlistItem> existing = db.wishlistDao().getAll();
                boolean found = false;
                for (WishlistItem wi : existing) {
                    if (wi.itemName.equalsIgnoreCase(g.itemName)) {
                        found = true;
                        break;
                    }
                }
                if (!found) {
                    WishlistItem wi = new WishlistItem();
                    wi.itemName  = g.itemName;
                    wi.price     = g.budget;
                    wi.storeHint = g.storeHint;
                    wi.priority  = "Medium";
                    wi.rating    = 0;
                    wi.obtained  = false;
                    wi.addedDate = new java.text.SimpleDateFormat("dd/MM/yyyy",
                            java.util.Locale.getDefault()).format(new java.util.Date());
                    db.wishlistDao().insert(wi);
                }
                Toast.makeText(this, "Added to wishlist!", Toast.LENGTH_SHORT).show();

            } else {
                // ── REMOVE FIX — delete from wishlist table by name ──
                List<WishlistItem> existing = db.wishlistDao().getAll();
                for (WishlistItem wi : existing) {
                    if (wi.itemName.equalsIgnoreCase(g.itemName)) {
                        db.wishlistDao().delete(wi);
                        break;
                    }
                }
                // ────────────────────────────────────────────────────
                Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show();
            }
            loadGifts();

        } else if (item.getItemId() == 3) {
            // Delete
            new AlertDialog.Builder(this)
                    .setTitle("Delete Gift")
                    .setMessage("Delete \"" + g.itemName + "\"? This cannot be undone.")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.giftDao().delete(g);
                        loadGifts();
                        Toast.makeText(this, "Gift deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
        return true;
    }

    void showBudgetSummary() {
        List<Gift> all = db.giftDao().getAll();
        double total   = all.stream().mapToDouble(g -> g.budget).sum();
        double spent   = all.stream().filter(g -> g.purchased).mapToDouble(g -> g.budget).sum();
        double pending = total - spent;
        new AlertDialog.Builder(this)
                .setTitle("Budget Summary")
                .setMessage(
                        "Total planned:  Rs." + (int) total +
                                "\nAlready spent:  Rs." + (int) spent +
                                "\nStill needed:   Rs." + (int) pending +
                                "\n\nTotal gifts:    " + all.size() +
                                "\nPurchased:      " + all.stream().filter(g -> g.purchased).count())
                .setPositiveButton("OK", null)
                .show();
    }

    void logout() {
        new AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Are you sure you want to logout?")
                .setPositiveButton("Logout", (d, w) -> {
                    getSharedPreferences("GiftPlannerPrefs", MODE_PRIVATE)
                            .edit().clear().apply();
                    startActivity(new Intent(this, LoginActivity.class));
                    finish();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadGifts();
    }
}