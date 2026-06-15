package com.example.giftplanner;

import android.app.AlarmManager;
import android.app.DatePickerDialog;
import android.app.PendingIntent;
import android.app.TimePickerDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class AddGiftActivity extends AppCompatActivity {

    EditText etGiftName, etNotes, etBudget, etStore;
    Spinner spinnerPerson, spinnerOccasion;
    RadioGroup rgCategory;
    TextView tvDate, tvTime, tvAddTitle;
    ImageView ivGiftPhoto;
    CheckBox cbPurchased, cbWishlist, cbReminder;

    String selectedDate = "";
    String selectedTime = "";
    int editGiftId = -1;

    AppDatabase db;

    final String[] occasions = {"Birthday", "Anniversary", "Festival",
            "Wedding", "Graduation", "Other"};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_gift);

        db = AppDatabase.getInstance(this);

        etGiftName      = findViewById(R.id.etGiftName);
        etNotes         = findViewById(R.id.etNotes);
        etBudget        = findViewById(R.id.etBudget);
        etStore         = findViewById(R.id.etStore);
        spinnerPerson   = findViewById(R.id.spinnerPerson);
        spinnerOccasion = findViewById(R.id.spinnerOccasion);
        rgCategory      = findViewById(R.id.rgCategory);
        tvDate          = findViewById(R.id.tvDate);
        tvTime          = findViewById(R.id.tvTime);
        tvAddTitle      = findViewById(R.id.tvAddTitle);
        ivGiftPhoto     = findViewById(R.id.ivGiftPhoto);
        cbPurchased     = findViewById(R.id.cbPurchased);
        cbWishlist      = findViewById(R.id.cbWishlist);
        cbReminder      = findViewById(R.id.cbReminder);

        // People spinner
        List<String> people = db.personDao().getAllNames();
        if (people == null || people.isEmpty()) {
            people = new ArrayList<>();
            people.add("Add people first in People screen");
        }
        spinnerPerson.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, people));

        // Occasions spinner
        spinnerOccasion.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, occasions));

        // Edit mode
        editGiftId = getIntent().getIntExtra("giftId", -1);
        if (editGiftId != -1) {
            tvAddTitle.setText("Edit Gift");
            prefillForEdit(editGiftId);
        }

        // Date picker
        findViewById(R.id.btnPickDate).setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                selectedDate = day + "/" + (month + 1) + "/" + year;
                tvDate.setText("Selected: " + selectedDate);
                tvDate.setTextColor(0xFFAD1457);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH),
                    c.get(Calendar.DAY_OF_MONTH)).show();
        });

        // Time picker
        findViewById(R.id.btnPickTime).setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new TimePickerDialog(this, (view, hour, minute) -> {
                selectedTime = String.format("%02d:%02d", hour, minute);
                tvTime.setText("Reminder at: " + selectedTime);
                tvTime.setTextColor(0xFF6A1B9A);
            }, c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE), true).show();
        });

        // Image picker
        ActivityResultLauncher<Intent> imgLauncher = registerForActivityResult(
                new ActivityResultContracts.StartActivityForResult(), result -> {
                    if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                        Uri uri = result.getData().getData();
                        ivGiftPhoto.setImageURI(uri);
                    }
                });
        findViewById(R.id.btnPickImage).setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK);
            intent.setType("image/*");
            imgLauncher.launch(intent);
        });

        // Save
        findViewById(R.id.btnSave).setOnClickListener(v -> saveGift());
    }

    void prefillForEdit(int id) {
        Gift g = db.giftDao().getById(id);
        if (g == null) return;
        etGiftName.setText(g.itemName);
        etNotes.setText(g.notes);
        etBudget.setText(String.valueOf((int) g.budget));
        etStore.setText(g.storeHint);
        selectedDate = g.eventDate != null ? g.eventDate : "";
        selectedTime = g.reminderTime != null ? g.reminderTime : "";
        if (!selectedDate.isEmpty()) {
            tvDate.setText("Selected: " + selectedDate);
            tvDate.setTextColor(0xFFAD1457);
        }
        if (!selectedTime.isEmpty()) {
            tvTime.setText("Reminder at: " + selectedTime);
            tvTime.setTextColor(0xFF6A1B9A);
        }
        cbPurchased.setChecked(g.purchased);
        cbWishlist.setChecked(g.wishlisted);

        // Set spinner to correct person
        List<String> people = db.personDao().getAllNames();
        if (people != null) {
            int idx = people.indexOf(g.personName);
            if (idx >= 0) spinnerPerson.setSelection(idx);
        }

        // Set spinner to correct occasion
        for (int i = 0; i < occasions.length; i++) {
            if (occasions[i].equals(g.occasion)) {
                spinnerOccasion.setSelection(i);
                break;
            }
        }
    }

    void saveGift() {
        String name = etGiftName.getText().toString().trim();
        if (name.isEmpty()) {
            etGiftName.setError("Please enter a gift name");
            etGiftName.requestFocus();
            return;
        }

        int radioId = rgCategory.getCheckedRadioButtonId();
        if (radioId == -1) {
            Toast.makeText(this, "Please select a category", Toast.LENGTH_SHORT).show();
            return;
        }
        String category = ((RadioButton) findViewById(radioId)).getText().toString();

        String budgetStr = etBudget.getText().toString().trim();
        double budget = budgetStr.isEmpty() ? 0 : Double.parseDouble(budgetStr);

        Gift gift = new Gift();
        if (editGiftId != -1) gift.id = editGiftId;

        gift.itemName    = name;
        gift.notes       = etNotes.getText().toString().trim();
        gift.personName  = spinnerPerson.getSelectedItem().toString();
        gift.occasion    = spinnerOccasion.getSelectedItem().toString();
        gift.category    = category;
        gift.eventDate   = selectedDate;
        gift.reminderTime = selectedTime;
        gift.budget      = budget;
        gift.storeHint   = etStore.getText().toString().trim();
        gift.purchased   = cbPurchased.isChecked();
        gift.wishlisted  = cbWishlist.isChecked();
        gift.rating      = 0;

        if (editGiftId == -1) {
            db.giftDao().insert(gift);
            Toast.makeText(this, "Gift added!", Toast.LENGTH_SHORT).show();
        } else {
            db.giftDao().update(gift);
            Toast.makeText(this, "Gift updated!", Toast.LENGTH_SHORT).show();
        }

        // ── WISHLIST FIX — actually insert into wishlist table ────
        if (cbWishlist.isChecked()) {
            // Only add if not already in wishlist
            List<WishlistItem> existing = db.wishlistDao().getAll();
            boolean alreadyExists = false;
            for (WishlistItem wi : existing) {
                if (wi.itemName.equalsIgnoreCase(gift.itemName)) {
                    alreadyExists = true;
                    break;
                }
            }
            if (!alreadyExists) {
                WishlistItem wi = new WishlistItem();
                wi.itemName  = gift.itemName;
                wi.price     = gift.budget;
                wi.storeHint = gift.storeHint;
                wi.priority  = "Medium";
                wi.rating    = 0;
                wi.obtained  = false;
                wi.addedDate = new SimpleDateFormat("dd/MM/yyyy",
                        Locale.getDefault()).format(new Date());
                db.wishlistDao().insert(wi);
                Toast.makeText(this, "Also added to wishlist!",
                        Toast.LENGTH_SHORT).show();
            }
        }
        // ──────────────────────────────────────────────────────────

        if (cbReminder.isChecked() && !selectedDate.isEmpty()
                && !selectedTime.isEmpty()) {
            scheduleNotification(gift);
        }

        finish();
    }

    void scheduleNotification(Gift gift) {
        try {
            Intent intent = new Intent(this, GiftReminderReceiver.class);
            intent.putExtra("giftName", gift.itemName);
            intent.putExtra("person",   gift.personName);
            intent.putExtra("occasion", gift.occasion);

            PendingIntent pi = PendingIntent.getBroadcast(this,
                    gift.itemName.hashCode(), intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

            String[] dp = gift.eventDate.split("/");
            String[] tp = gift.reminderTime.split(":");
            Calendar cal = Calendar.getInstance();
            cal.set(Integer.parseInt(dp[2].trim()),
                    Integer.parseInt(dp[1].trim()) - 1,
                    Integer.parseInt(dp[0].trim()),
                    Integer.parseInt(tp[0].trim()),
                    Integer.parseInt(tp[1].trim()), 0);

            AlarmManager am = (AlarmManager) getSystemService(ALARM_SERVICE);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (am.canScheduleExactAlarms())
                    am.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
                else
                    am.set(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            } else {
                am.setExact(AlarmManager.RTC_WAKEUP, cal.getTimeInMillis(), pi);
            }
            Toast.makeText(this, "Reminder set for " + gift.eventDate
                    + " at " + gift.reminderTime, Toast.LENGTH_SHORT).show();
        } catch (Exception e) {
            Toast.makeText(this, "Could not set reminder — check date/time",
                    Toast.LENGTH_SHORT).show();
        }
    }
}