package com.abdullah.foodrecipeapp.view;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.abdullah.foodrecipeapp.R;
import com.abdullah.foodrecipeapp.model.Categories;
import com.abdullah.foodrecipeapp.model.Recipe;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Shows recipes as cards in a RecyclerView. */
public class RecipeAdapter extends RecyclerView.Adapter<RecipeAdapter.Holder> {

    /** Called when a recipe card is tapped. */
    public interface OnRecipeClickListener {
        /** @param recipe the tapped recipe */
        void onRecipeClick(Recipe recipe);
    }

    private final List<Recipe> items = new ArrayList<>();
    private final boolean showStatus;
    private final OnRecipeClickListener listener;

    /**
     * Creates the adapter.
     *
     * @param showStatus true to show the status badge on every card
     * @param listener   called when a card is tapped
     */
    public RecipeAdapter(boolean showStatus, OnRecipeClickListener listener) {
        this.showStatus = showStatus;
        this.listener = listener;
    }

    /** @param recipes the recipes to show, replaces the old list */
    public void setItems(List<Recipe> recipes) {
        items.clear();
        items.addAll(recipes);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_recipe, parent, false);
        return new Holder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        Recipe recipe = items.get(position);
        holder.title.setText(recipe.getTitle());
        holder.meta.setText(Categories.nameOf(recipe.getCategoryId())
                + "  •  " + recipe.getServings() + " servings");
        int count = recipe.getReviews().size();
        holder.rating.setText(count == 0 ? "No reviews yet"
                : String.format(Locale.US, "★ %.1f  (%d)", recipe.getAvgRating(), count));
        if (showStatus) {
            StatusStyle.apply(holder.status, recipe.getStatus());
            holder.status.setVisibility(View.VISIBLE);
        } else {
            holder.status.setVisibility(View.GONE);
        }
        holder.itemView.setOnClickListener(v -> listener.onRecipeClick(recipe));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    /** Holds the views of one card. */
    static class Holder extends RecyclerView.ViewHolder {
        private final TextView title;
        private final TextView meta;
        private final TextView rating;
        private final TextView status;

        Holder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.titleText);
            meta = itemView.findViewById(R.id.metaText);
            rating = itemView.findViewById(R.id.ratingText);
            status = itemView.findViewById(R.id.statusBadge);
        }
    }
}