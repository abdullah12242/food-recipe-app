package com.abdullah.foodrecipeapp.view;

import android.content.res.ColorStateList;
import android.widget.TextView;
import androidx.core.content.ContextCompat;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.model.RecipeStatus;

/** Text and color of the status badge of a recipe. */
final class StatusStyle {

    private StatusStyle() {
    }

    /**
     * Shows a status on a badge.
     *
     * @param badge  the badge view
     * @param status the status to show
     */
    static void apply(TextView badge, RecipeStatus status) {
        badge.setText(label(status));
        int color = ContextCompat.getColor(badge.getContext(), colorOf(status));
        badge.setBackgroundTintList(ColorStateList.valueOf(color));
    }

    private static String label(RecipeStatus status) {
        switch (status) {
            case DRAFT:
                return "Draft";
            case PENDING_REVIEW:
                return "Pending review";
            case PUBLISHED:
                return "Published";
            case REJECTED:
                return "Rejected";
            case ARCHIVED:
                return "Archived";
            default:
                return status.name();
        }
    }

    private static int colorOf(RecipeStatus status) {
        switch (status) {
            case PUBLISHED:
                return R.color.status_published;
            case PENDING_REVIEW:
                return R.color.status_pending;
            case REJECTED:
                return R.color.status_rejected;
            default:
                return R.color.status_neutral;
        }
    }
}