package com.sky.account.ui.bill;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sky.account.R;
import com.sky.account.data.CategoryIconResolver;
import com.sky.account.data.model.Record;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class RecordAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_RECORD = 1;

    public interface OnRecordClickListener {
        void onRecordClick(Record record);
        void onRecordLongClick(Record record);
    }

    private final List<RecordListGrouper.Item> items = new ArrayList<>();
    private final java.text.SimpleDateFormat timeFormat = new java.text.SimpleDateFormat("HH:mm", Locale.getDefault());
    private OnRecordClickListener listener;

    public void setOnRecordClickListener(OnRecordClickListener listener) {
        this.listener = listener;
    }

    public void setRecords(List<Record> records) {
        items.clear();
        if (records == null || records.isEmpty()) {
            notifyDataSetChanged();
            return;
        }

        items.addAll(RecordListGrouper.group(records, System.currentTimeMillis()));
        notifyDataSetChanged();
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof RecordListGrouper.HeaderItem) return TYPE_HEADER;
        return TYPE_RECORD;
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == TYPE_HEADER) {
            return new HeaderViewHolder(inflater.inflate(R.layout.item_record_header, parent, false));
        }
        return new RecordViewHolder(inflater.inflate(R.layout.item_record, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        if (holder instanceof HeaderViewHolder) {
            HeaderViewHolder h = (HeaderViewHolder) holder;
            RecordListGrouper.HeaderItem item = (RecordListGrouper.HeaderItem) items.get(position);
            h.tvDate.setText(item.getDate());
            h.tvDaySummary.setText(String.format(Locale.getDefault(),
                    "支 ¥%.2f  收 ¥%.2f", item.getExpense() / 100.0, item.getIncome() / 100.0));
            h.tvDaySummary.setVisibility(View.VISIBLE);
        } else if (holder instanceof RecordViewHolder) {
            RecordViewHolder h = (RecordViewHolder) holder;
            Record record = ((RecordListGrouper.RecordItem) items.get(position)).getRecord();

            h.icon.setImageResource(CategoryIconResolver.resolve(
                    record.getType(),
                    record.getCategoryId(),
                    record.getCategoryName(),
                    record.getCategoryIcon()
            ));
            String catName = record.getCategoryName();
            h.tvCategory.setText(catName != null ? catName : "");

            String note = record.getNote();
            if (note != null && !note.isEmpty()) {
                h.tvNote.setText(note);
                h.tvNote.setVisibility(View.VISIBLE);
            } else {
                h.tvNote.setVisibility(View.GONE);
            }

            boolean isExpense = record.getType() == 0;
            String prefix = isExpense ? "-" : "+";
            h.tvAmount.setText(String.format(Locale.getDefault(), "%s¥%.2f", prefix, record.getAmount() / 100.0));
            h.tvAmount.setTextColor(h.itemView.getContext().getColor(
                    isExpense ? R.color.expense_red : R.color.income_green));

            h.tvTime.setText(timeFormat.format(new Date(record.getTime())));

            h.itemView.setOnClickListener(v -> {
                if (listener != null) listener.onRecordClick(record);
            });
            h.itemView.setOnLongClickListener(v -> {
                if (listener != null) listener.onRecordLongClick(record);
                return true;
            });
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvDaySummary;

        HeaderViewHolder(View view) {
            super(view);
            tvDate = view.findViewById(R.id.tv_date);
            tvDaySummary = view.findViewById(R.id.tv_day_summary);
        }
    }

    static class RecordViewHolder extends RecyclerView.ViewHolder {
        ImageView icon;
        TextView tvCategory, tvNote, tvAmount, tvTime;

        RecordViewHolder(View view) {
            super(view);
            icon = view.findViewById(R.id.iv_icon);
            tvCategory = view.findViewById(R.id.tv_category);
            tvNote = view.findViewById(R.id.tv_note);
            tvAmount = view.findViewById(R.id.tv_amount);
            tvTime = view.findViewById(R.id.tv_time);
        }
    }

}
