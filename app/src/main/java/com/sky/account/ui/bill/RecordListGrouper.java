package com.sky.account.ui.bill;

import com.sky.account.data.model.Record;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

final class RecordListGrouper {

    private static final ThreadLocal<SimpleDateFormat> DATE_FORMAT_TL = ThreadLocal.withInitial(
            () -> new SimpleDateFormat("MM月dd日 EEEE", Locale.getDefault()));

    private RecordListGrouper() {
    }

    static List<Item> group(List<Record> records, long now) {
        List<Item> items = new ArrayList<>();
        if (records == null || records.isEmpty()) {
            return items;
        }

        SimpleDateFormat dateFormat = DATE_FORMAT_TL.get();
        Map<String, List<Record>> grouped = new LinkedHashMap<>();

        for (Record record : records) {
            String dateKey = getDateKey(record.getTime(), now, dateFormat);
            List<Record> dayRecords = grouped.get(dateKey);
            if (dayRecords == null) {
                dayRecords = new ArrayList<>();
                grouped.put(dateKey, dayRecords);
            }
            dayRecords.add(record);
        }

        for (Map.Entry<String, List<Record>> entry : grouped.entrySet()) {
            long dayExpense = 0;
            long dayIncome = 0;
            for (Record record : entry.getValue()) {
                if (record.getType() == 0) {
                    dayExpense += record.getAmount();
                } else {
                    dayIncome += record.getAmount();
                }
            }

            items.add(new HeaderItem(entry.getKey(), dayExpense, dayIncome));
            for (Record record : entry.getValue()) {
                items.add(new RecordItem(record));
            }
        }

        return items;
    }

    private static String getDateKey(long timestamp, long now, SimpleDateFormat dateFormat) {
        Calendar cal = Calendar.getInstance();
        cal.setTimeInMillis(timestamp);
        Calendar today = Calendar.getInstance();
        today.setTimeInMillis(now);

        if (isSameDay(cal, today)) return "今天";

        Calendar yesterday = Calendar.getInstance();
        yesterday.setTimeInMillis(now);
        yesterday.add(Calendar.DAY_OF_MONTH, -1);
        if (isSameDay(cal, yesterday)) return "昨天";

        return dateFormat.format(new Date(timestamp));
    }

    private static boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    interface Item {
    }

    static final class HeaderItem implements Item {
        private final String date;
        private final long expense;
        private final long income;

        HeaderItem(String date, long expense, long income) {
            this.date = date;
            this.expense = expense;
            this.income = income;
        }

        String getDate() {
            return date;
        }

        long getExpense() {
            return expense;
        }

        long getIncome() {
            return income;
        }
    }

    static final class RecordItem implements Item {
        private final Record record;

        RecordItem(Record record) {
            this.record = record;
        }

        Record getRecord() {
            return record;
        }
    }
}
