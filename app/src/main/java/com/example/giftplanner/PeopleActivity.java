package com.example.giftplanner;

import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.ContextMenu;
import android.view.LayoutInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Calendar;
import java.util.List;

public class PeopleActivity extends AppCompatActivity {

    AppDatabase db;
    List<Person> people;
    ListView listPeople;

    final String[] relationships = {"Friend", "Family", "Partner", "Colleague", "Other"};

    // Avatar background colors — cycles through these
    final int[] avatarColors = {0xFFAD1457, 0xFF6A1B9A, 0xFF00695C, 0xFF37474F, 0xFFE65100, 0xFF1565C0};

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_people);

        db = AppDatabase.getInstance(this);
        listPeople = findViewById(R.id.listPeople);

        registerForContextMenu(listPeople);

        // Tap to open gift history
        listPeople.setOnItemClickListener((parent, view, pos, id) -> {
            Intent intent = new Intent(this, PersonHistoryActivity.class);
            intent.putExtra("personName", people.get(pos).name);
            startActivity(intent);
        });

        // Add person button
        findViewById(R.id.btnAddPerson).setOnClickListener(v -> showAddPersonDialog());

        loadPeople();
    }

    void loadPeople() {
        people = db.personDao().getAll();
        listPeople.setAdapter(new PeopleAdapter());
    }

    void showAddPersonDialog() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Add Person");

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(60, 24, 60, 16);

        EditText etName = new EditText(this);
        etName.setHint("Full name *");
        etName.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);

        TextView tvRelLabel = new TextView(this);
        tvRelLabel.setText("Relationship:");
        tvRelLabel.setPadding(0, 12, 0, 4);

        Spinner spinRelation = new Spinner(this);
        spinRelation.setAdapter(new ArrayAdapter<>(this,
                android.R.layout.simple_spinner_dropdown_item, relationships));

        final String[] bday = {""};
        Button btnBday = new Button(this);
        btnBday.setText("Pick Birthday (optional)");
        btnBday.setBackgroundColor(0xFFEDE7F6);
        btnBday.setTextColor(0xFF6A1B9A);
        btnBday.setOnClickListener(v -> {
            Calendar c = Calendar.getInstance();
            new DatePickerDialog(this, (view, year, month, day) -> {
                bday[0] = day + "/" + (month + 1) + "/" + year;
                btnBday.setText("Birthday: " + bday[0]);
            }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH)).show();
        });

        layout.addView(etName);
        layout.addView(tvRelLabel);
        layout.addView(spinRelation);
        layout.addView(btnBday);
        builder.setView(layout);

        builder.setPositiveButton("Save", (d, w) -> {
            String name = etName.getText().toString().trim();
            if (name.isEmpty()) {
                Toast.makeText(this, "Please enter a name", Toast.LENGTH_SHORT).show();
                return;
            }
            Person p = new Person();
            p.name         = name;
            p.relationship = spinRelation.getSelectedItem().toString();
            p.birthday     = bday[0];
            db.personDao().insert(p);
            loadPeople();
            Toast.makeText(this, name + " added!", Toast.LENGTH_SHORT).show();
        });
        builder.setNegativeButton("Cancel", null);
        builder.show();
    }

    // Context menu — long press
    @Override
    public void onCreateContextMenu(ContextMenu menu, View v, ContextMenu.ContextMenuInfo info) {
        super.onCreateContextMenu(menu, v, info);
        menu.setHeaderTitle("Person Options");
        menu.add(0, 1, 0, "View gift history");
        menu.add(0, 2, 0, "Delete person");
    }

    @Override
    public boolean onContextItemSelected(MenuItem item) {
        AdapterView.AdapterContextMenuInfo info =
                (AdapterView.AdapterContextMenuInfo) item.getMenuInfo();
        if (info == null || info.position >= people.size()) return false;
        Person selected = people.get(info.position);

        if (item.getItemId() == 1) {
            Intent intent = new Intent(this, PersonHistoryActivity.class);
            intent.putExtra("personName", selected.name);
            startActivity(intent);
        } else if (item.getItemId() == 2) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Person")
                    .setMessage("Delete " + selected.name + "? Their gift records will remain.")
                    .setPositiveButton("Delete", (d, w) -> {
                        db.personDao().delete(selected);
                        loadPeople();
                        Toast.makeText(this, "Deleted", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("Cancel", null).show();
        }
        return true;
    }

    @Override
    protected void onResume() { super.onResume(); loadPeople(); }

    // Inner adapter
    class PeopleAdapter extends BaseAdapter {
        @Override public int getCount() { return people.size(); }
        @Override public Object getItem(int pos) { return people.get(pos); }
        @Override public long getItemId(int pos) { return people.get(pos).id; }

        @Override
        public View getView(int pos, View cv, ViewGroup parent) {
            if (cv == null) {
                cv = LayoutInflater.from(PeopleActivity.this)
                        .inflate(R.layout.item_person_card, parent, false);
            }
            Person p = people.get(pos);

            TextView tvAvatar   = cv.findViewById(R.id.tvAvatar);
            TextView tvName     = cv.findViewById(R.id.tvPersonName);
            TextView tvRelation = cv.findViewById(R.id.tvPersonRelation);
            TextView tvBirthday = cv.findViewById(R.id.tvPersonBirthday);
            TextView tvCount    = cv.findViewById(R.id.tvGiftCount);

            // Avatar — first letter of name with cycling color
            String initial = p.name.substring(0, 1).toUpperCase();
            tvAvatar.setText(initial);
            tvAvatar.setBackgroundColor(avatarColors[pos % avatarColors.length]);

            tvName.setText(p.name);
            tvRelation.setText(p.relationship);

            // Birthday with countdown
            if (p.birthday != null && !p.birthday.isEmpty()) {
                long days = CountdownHelper.getDaysUntil(p.birthday);
                if (days >= 0 && days <= 30) {
                    tvBirthday.setText("Birthday: " + p.birthday + " — " + CountdownHelper.getLabel(days) + "!");
                    tvBirthday.setTextColor(0xFFAD1457);
                } else {
                    tvBirthday.setText("Birthday: " + p.birthday);
                    tvBirthday.setTextColor(0xFF78757E);
                }
                tvBirthday.setVisibility(View.VISIBLE);
            } else {
                tvBirthday.setVisibility(View.GONE);
            }

            // Gift count badge
            List<Gift> gifts = db.giftDao().getByPerson(p.name);
            tvCount.setText(gifts.size() + " gift" + (gifts.size() == 1 ? "" : "s"));

            return cv;
        }
    }
}
