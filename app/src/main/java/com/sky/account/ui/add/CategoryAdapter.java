package com.sky.account.ui.add;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sky.account.R;

import java.util.List;

public class CategoryAdapter extends RecyclerView.Adapter<CategoryAdapter.ViewHolder> {

    public static class Category {
        public final int id;
        public final String name;
        public final int iconRes;
        public final int type; // 0=expense, 1=income

        public Category(int id, String name, int iconRes, int type) {
            this.id = id;
            this.name = name;
            this.iconRes = iconRes;
            this.type = type;
        }
    }

    public interface OnCategoryClickListener {
        void onCategoryClick(Category category);
    }

    private final List<Category> categories;
    private int selectedId = -1;
    private OnCategoryClickListener listener;

    public CategoryAdapter(List<Category> categories) {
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
        Category category = categories.get(position);
        holder.icon.setImageResource(category.iconRes);
        holder.name.setText(category.name);

        boolean selected = category.id == selectedId;
        holder.itemView.setBackgroundResource(
                selected ? R.drawable.bg_category_selected : R.drawable.bg_category_item);
        holder.name.setTextColor(holder.itemView.getContext().getColor(
                selected ? R.color.primary : R.color.text_secondary));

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
