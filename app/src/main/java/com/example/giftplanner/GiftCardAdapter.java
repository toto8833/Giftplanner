package com.example.giftplanner;

import android.content.Context;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;

import java.util.List;

public class GiftCardAdapter extends ArrayAdapter<Gift> {

    private final Context context;
    private final List<Gift> gifts;
    private final AppDatabase db;
    private final Runnable refreshCallback;

    public GiftCardAdapter(Context ctx, List<Gift> list, Runnable refresh) {
        super(ctx, 0, list);
        context = ctx;
        gifts = list;
        db = AppDatabase.getInstance(ctx);
        refreshCallback = refresh;
    }

    @Override
    public View getView(int pos, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_gift_card, parent, false);
        }

        Gift g = gifts.get(pos);

        TextView tvName      = convertView.findViewById(R.id.tvGiftName);
        TextView tvPerson    = convertView.findViewById(R.id.tvGiftPerson);
        TextView tvCountdown = convertView.findViewById(R.id.tvCountdown);
        TextView tvBudget    = convertView.findViewById(R.id.tvGiftBudget);
        TextView tvStore     = convertView.findViewById(R.id.tvStoreHint);
        CheckBox cbBought    = convertView.findViewById(R.id.cbBought);
        RatingBar ratingBar  = convertView.findViewById(R.id.ratingGift);
        View accent          = convertView.findViewById(R.id.viewAccent);
        ImageView ivIcon     = convertView.findViewById(R.id.ivOccasionIcon);

        // ── Critical fix — let long press pass through to ListView ─
        cbBought.setFocusable(false);
        cbBought.setLongClickable(false);
        ratingBar.setFocusable(false);
        ratingBar.setLongClickable(false);
        convertView.setLongClickable(true);
        // ──────────────────────────────────────────────────────────

        // Gift name
        tvName.setText(g.itemName);
        tvPerson.setText("For " + g.personName + "  \u00B7  " + g.occasion);
        tvBudget.setText("Rs." + (int) g.budget);
        tvStore.setText(g.storeHint != null && !g.storeHint.isEmpty() ? g.storeHint : "");
        ratingBar.setRating(g.rating);

        // Countdown badge
        long days = CountdownHelper.getDaysUntil(g.eventDate);
        tvCountdown.setText(CountdownHelper.getLabel(days));
        tvCountdown.setTextColor(CountdownHelper.getBadgeColor(days));

        // Accent bar + occasion icon
        String occasion = g.occasion != null ? g.occasion : "";
        switch (occasion) {
            case "Birthday":
                accent.setBackgroundColor(0xFFAD1457);
                ivIcon.setImageResource(R.drawable.ic_birthday);
                break;
            case "Anniversary":
                accent.setBackgroundColor(0xFF6A1B9A);
                ivIcon.setImageResource(R.drawable.ic_anniversary);
                break;
            case "Festival":
                accent.setBackgroundColor(0xFFE65100);
                ivIcon.setImageResource(R.drawable.ic_festival);
                break;
            case "Wedding":
                accent.setBackgroundColor(0xFF00695C);
                ivIcon.setImageResource(R.drawable.ic_wedding);
                break;
            case "Graduation":
                accent.setBackgroundColor(0xFF1565C0);
                ivIcon.setImageResource(R.drawable.ic_gift_logo);
                break;
            default:
                accent.setBackgroundColor(0xFF546E7A);
                ivIcon.setImageResource(R.drawable.ic_gift_logo);
                break;
        }

        // Strikethrough if purchased
        if (g.purchased) {
            tvName.setPaintFlags(tvName.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            tvName.setTextColor(0xFF9E9E9E);
        } else {
            tvName.setPaintFlags(tvName.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            tvName.setTextColor(0xFFFFFFFF);
        }

        // Checkbox
        cbBought.setOnCheckedChangeListener(null);
        cbBought.setChecked(g.purchased);
        cbBought.setOnCheckedChangeListener((btn, checked) -> {
            g.purchased = checked;
            db.giftDao().update(g);
            notifyDataSetChanged();
            if (refreshCallback != null) refreshCallback.run();
        });

        // Rating
        ratingBar.setOnRatingBarChangeListener((rb, rating, fromUser) -> {
            if (fromUser) {
                g.rating = rating;
                db.giftDao().update(g);
            }
        });

        return convertView;
    }
}