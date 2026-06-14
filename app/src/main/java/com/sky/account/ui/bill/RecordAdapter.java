package com.sky.account.ui.bill;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.sky.account.R;
import com.sky.account.data.model.Record;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class RecordAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_HEADER = 0;
    private static final int TYPE_RECORD = 1;

    public interface OnRecordClickListener {
        void onRecordClick(Record record);
        void onRecordLongClick(Record record);
    }

    private final List<Object> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("MM月dd日 EEEE", Locale.getDefault());
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("HH:mm", Locale.getDefault());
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

        // 按日期分组
        Map<String, List<Record>> grouped = new HashMap<>();
        List<String> dateOrder = new ArrayList<>();

        for (Record record : records) {
            String dateKey = getDateKey(record.getTime());
            if (!grouped.containsKey(dateKey)) {
                grouped.put(dateKey, new ArrayList<>());
                dateOrder.add(dateKey);
            }
            grouped.get(dateKey).add(record);
        }

        for (String dateKey : dateOrder) {
            List<Record> dayRecords = grouped.get(dateKey);
            items.add(dateKey); // 日期头

            double dayExpense = 0, dayIncome = 0;
            for (Record r : dayRecords) {
                if (r.getType() == 0) dayExpense += r.getAmount();
                else dayIncome += r.getAmount();
            }
            items.add(new DaySummary(dayExpense, dayIncome));
            items.addAll(dayRecords);
        }

        notifyDataSetChanged();
    }

    private String getDateKey(long timestamp) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        Calendar today = Calendar.getInstance();

        if (isSameDay(cal, today)) return "今天";

        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_MONTH, -1);
        if (isSameDay(cal, yesterday)) return "昨天";

        return dateFormat.format(new Date(timestamp));
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) return TYPE_HEADER;
        if (items.get(position) instanceof DaySummary) return TYPE_HEADER;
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
            Object item = items.get(position);
            if (item instanceof String) {
                h.tvDate.setText((String) item);
                // 下一个 item 是 DaySummary
                if (position + 1 < items.size() && items.get(position + 1) instanceof DaySummary) {
                    DaySummary summary = (DaySummary) items.get(position + 1);
                    h.tvDaySummary.setText(String.format(Locale.getDefault(),
                            "支 ¥%.2f  收 ¥%.2f", summary.expense, summary.income));
                }
                h.tvDaySummary.setVisibility(View.VISIBLE);
            }
        } else if (holder instanceof RecordViewHolder) {
            RecordViewHolder h = (RecordViewHolder) holder;
            Record record = (Record) items.get(position);

            h.icon.setImageResource(record.getCategoryIcon());
            h.tvCategory.setText(record.getCategoryName());

            String note = record.getNote();
            if (note != null && !note.isEmpty()) {
                h.tvNote.setText(note);
                h.tvNote.setVisibility(View.VISIBLE);
            } else {
                h.tvNote.setVisibility(View.GONE);
            }

            boolean isExpense = record.getType() == 0;
            String prefix = isExpense ? "-" : "+";
            h.tvAmount.setText(String.format(Locale.getDefault(), "%s¥%.2f", prefix, record.getAmount()));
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

    static class DaySummary {
        final double expense;
        final double income;

        DaySummary(double expense, double income) {
            this.expense = expense;
            this.income = income;
        }
    }
}
