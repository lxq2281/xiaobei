package com.sky.account.ui.add;

import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sky.account.R;
import com.sky.account.data.CategoryCatalog;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public interface OnCategoryClickListener {
        void onCategoryClick(CategoryCatalog.Category category);
    }

    private final List<CategoryCatalog.Category> categories;
    private int selectedId = -1;
    private OnCategoryClickListener listener;

    public CategoryAdapter(List<CategoryCatalog.Category> categories) {
        this.categories = categories;
    }

    public void setOnCategoryClickListener(OnCategoryClickListener listener) {
        this.listener = listener;
    }

    public void setSelectedId(int id) {
        int oldPos = findPositionById(selectedId);
        int newPos = findPositionById(id);
        selectedId = id;
        if (oldPos >= 0) notifyItemChanged(oldPos);
        if (newPos >= 0) notifyItemChanged(newPos);
    }

    public int getSelectedId() {
        return selectedId;
    }

    private int findPositionById(int id) {
        for (int i = 0; i < categories.size(); i++) {
            if (categories.get(i).id == id) return i;
        }
        return -1;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_category, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        CategoryCatalog.Category category = categories.get(position);
        holder.icon.setImageResource(category.iconRes);
        holder.name.setText(category.name);
        holder.icon.setContentDescription(category.name);

        boolean selected = category.id == selectedId;
        holder.itemView.setBackgroundResource(
                selected ? R.drawable.bg_category_selected : R.drawable.bg_category_item);
        int contentColor = holder.itemView.getContext().getColor(
                selected ? R.color.primary : R.color.text_secondary);
        holder.name.setTextColor(contentColor);
        holder.icon.setImageTintList(ColorStateList.valueOf(contentColor));

        holder.itemView.setOnClickListener(v -> {
            setSelectedId(category.id);
            if (listener != null) listener.onCategoryClick(category);
        });
    }

    @Override
    public int getItemCount() {
        return categories.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView name;

        ViewHolder(View view) {
            super(view);
            icon = view.findViewById(R.id.iv_category_icon);
            name = view.findViewById(R.id.tv_category_name);
        }
    }
}
