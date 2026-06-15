package com.example.giftplanner;

import android.app.AlertDialog;
import android.content.Intent;
import android.graphics.Paint;
import android.os.Bundle;
import android.text.InputType;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class WishlistActivity extends AppCompatActivity {

    AppDatabase db;
    List<WishlistItem> items;
    ListView listView;
    WishlistAdapter wishlistAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wishlist);

        db = AppDatabase.getInstance(this);
        listView = findViewById(R.id.listWishlist);

        registerForContextMenu(listView);

        // Share wishlist
        findViewById(R.id.btnShareWishlist).setOnClickListener(v -> shareWishlist());

        // Add new item
        findViewById(R.id.btnAddWishItem).setOnClickListener(v -> showAddDialog());

        loadItems();
    }

    void loadItems() {
        items = db.wishlistDao().getAll();
        double totalPending = db.wishlistDao().getTotalPending();
        ((TextView) findViewById(R.id.tvWishlistTotal))
                .setText("Total needed: Rs." + (int) totalPending);
        wishlistAdapter = new WishlistAdapter();
        listView.setAdapter(wishlistAdapter);
    }

    void showAddDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add to Wishlist");

        ScrollView sv = new ScrollView(this);
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 24, 60, 16);

        EditText etName = new EditText(this);
        etName.setHint("Item name *");
        etName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        EditText etPrice = new EditText(this);
        etPrice.setHint("Estimated price (Rs.)");
        etPrice.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);

        EditText etStore = new EditText(this);
        etStore.setHint("Where to buy (e.g. Amazon, Flipkart)");

        TextView tvPriLabel = new TextView(this);
        tvPriLabel.setText("Priority:");
        tvPriLabel.setPadding(0, 12, 0, 4);

        // Fixed RadioGroup — each button gets unique ID
        RadioGroup rgPriority = new RadioGroup(this);
        rgPriority.setOrientation(RadioGroup.HORIZONTAL);

        RadioButton rbHigh = new RadioButton(this);
        rbHigh.setId(View.generateViewId());
        rbHigh.setText("High");
        rbHigh.setTextColor(0xFFAD1457);

        RadioButton rbMed = new RadioButton(this);
        rbMed.setId(View.generateViewId());
        rbMed.setText("Medium");
        rbMed.setTextColor(0xFFE65100);

        RadioButton rbLow = new RadioButton(this);
        rbLow.setId(View.generateViewId());
        rbLow.setText("Low");
        rbLow.setTextColor(0xFF2E7D32);
        rbLow.setChecked(true);

        rgPriority.addView(rbHigh);
        rgPriority.addView(rbMed);
        rgPriority.addView(rbLow);

        TextView tvRateLabel = new TextView(this);
        tvRateLabel.setText("How much do you want it?");
        tvRateLabel.setPadding(0, 12, 0, 4);

        RatingBar rb = new RatingBar(this);
        rb.setNumStars(5);
        rb.setStepSize(1f);
        rb.setRating(3f);

        layout.addView(etName);
        layout.addView(etPrice);
        layout.addView(etStore);
        layout.addView(tvPriLabel);
        layout.addView(rgPriority);
        layout.addView(tvRateLabel);
        layout.addView(rb);
        sv.addView(layout);

        builder.setView(sv);
        builder.setPositiveButton("Add to Wishlist", (d, w) -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter item name", Toast.LENGTH_SHORT).show();
                return;
            }
            WishlistItem item = new WishlistItem();
            item.itemName  = name;
            String priceStr = etPrice.getText().toString().trim();
            item.price     = priceStr.isEmpty() ? 0 : Double.parseDouble(priceStr);
            item.storeHint = etStore.getText().toString().trim();
            int selId      = rgPriority.getCheckedRadioButtonId();
            item.priority  = selId == -1 ? "Medium" :
                    ((RadioButton) rgPriority.findViewById(selId)).getText().toString();
            item.rating    = rb.getRating();
            item.obtained  = false;
            item.addedDate = new SimpleDateFormat("dd/MM/yyyy",
                    Locale.getDefault()).format(new Date());
            db.wishlistDao().insert(item);
            loadItems();
            Toast.makeText(this, "Added to wishlist!", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    void shareWishlist() {
        if (items == null || items.isEmpty()) {
            Toast.makeText(this, "Your wishlist is empty!", Toast.LENGTH_SHORT).show();
            return;
        }
        StringBuilder sb = new StringBuilder();
        sb.append("Gift Planner Pro — My Wishlist\n");
        sb.append("==============================\n\n");
        double total = 0;
        int i = 1;
        for (WishlistItem item : items) {
            if (item.obtained) continue;
            sb.append(i++).append(". ").append(item.itemName).append("\n");
            if (item.price > 0)
                sb.append("   Price: Rs.").append((int) item.price).append("\n");
            if (item.storeHint != null && !item.storeHint.isEmpty())
                sb.append("   Buy from: ").append(item.storeHint).append("\n");
            sb.append("   Priority: ").append(item.priority).append("\n\n");
            total += item.price;
        }
        sb.append("==============================\n");
        sb.append("Total estimate: Rs.").append((int) total);
        sb.append("\n\nShared via Gift Planner Pro");

        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, sb.toString());
        shareIntent.putExtra(Intent.EXTRA_SUBJECT, "My Gift Wishlist");
        startActivity(Intent.createChooser(shareIntent, "Share wishlist via..."));
    }

    @Override
    public void onCreateContextMenu(ContextMenu menu, View v,
                                    ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        menu.setHeaderTitle("Wishlist Options");
        menu.add(0, 1, 0, "Mark as obtained");
        menu.add(0, 2, 0, "Delete item");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null || info.position >= items.size()) return false;
        WishlistItem wi = items.get(info.position);

        if (item.getItemId() == 1) {
            wi.obtained = true;
            db.wishlistDao().update(wi);
            loadItems();
            Toast.makeText(this, "Marked as obtained!", Toast.LENGTH_SHORT).show();
        } else if (item.getItemId() == 2) {
            db.wishlistDao().delete(wi);
            loadItems();
            Toast.makeText(this, "Removed from wishlist", Toast.LENGTH_SHORT).show();
        }
        return true;
    }

    class WishlistAdapter extends BaseAdapter {
        @Override public int getCount() { return items.size(); }
        @Override public Object getItem(int pos) { return items.get(pos); }
        @Override public long getItemId(int pos) { return items.get(pos).id; }

        @Override
        public View getView(int pos, View cv, ViewGroup parent) {
            if (cv == null) {
                cv = LayoutInflater.from(WishlistActivity.this)
                        .inflate(R.layout.item_wishlist, parent, false);
            }
            WishlistItem wi = items.get(pos);

            TextView tvName  = cv.findViewById(R.id.tvWishName);
            TextView tvStore = cv.findViewById(R.id.tvWishStore);
            TextView tvPrice = cv.findViewById(R.id.tvWishPrice);
            TextView tvPri   = cv.findViewById(R.id.tvWishPriority);
            RatingBar rb     = cv.findViewById(R.id.ratingWish);
            CheckBox cb      = cv.findViewById(R.id.cbObtained);

            tvName.setText(wi.itemName);
            tvStore.setText(wi.storeHint != null && !wi.storeHint.isEmpty()
                    ? wi.storeHint : "No store noted");
            tvPrice.setText("Rs." + (int) wi.price);
            rb.setRating(wi.rating);
            tvPri.setText(wi.priority);

            switch (wi.priority != null ? wi.priority : "Medium") {
                case "High":   tvPri.setTextColor(0xFFAD1457); break;
                case "Medium": tvPri.setTextColor(0xFFE65100); break;
                default:       tvPri.setTextColor(0xFF2E7D32);
            }

            if (wi.obtained) {
                tvName.setPaintFlags(tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
                tvName.setTextColor(0xFF9E9E9E);
            } else {
                tvName.setPaintFlags(tvName.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
                tvName.setTextColor(0xFFFFFFFF);
            }

            cb.setOnCheckedChangeListener(null);
            cb.setChecked(wi.obtained);
            cb.setOnCheckedChangeListener((btn, checked) -> {
                wi.obtained = checked;
                db.wishlistDao().update(wi);
                notifyDataSetChanged();
                loadItems();
            });

            return cv;
        }
    }
}