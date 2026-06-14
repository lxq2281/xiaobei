package com.sky.account.ui.bill;

import com.sky.account.data.model.Record;

import org.junit.Test;

import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class RecordListGrouperTest {

    @Test
    public void groupsOneHeaderPerDayWithSummaryAndRecords() {
        Calendar day = Calendar.getInstance();
        day.set(2026, Calendar.JUNE, 14, 10, 0, 0);
        day.set(Calendar.MILLISECOND, 0);
        long now = day.getTimeInMillis();

        Record expense = new Record(0, 1250, 0, "餐饮", 1, "", day.getTimeInMillis());
        day.set(Calendar.HOUR_OF_DAY, 12);
        Record income = new Record(1, 10000, 0, "工资", 2, "", day.getTimeInMillis());

        List<RecordListGrouper.Item> items = RecordListGrouper.group(
                Arrays.asList(expense, income),
                now
        );

        assertEquals(3, items.size());
        assertTrue(items.get(0) instanceof RecordListGrouper.HeaderItem);
        assertEquals(1250, ((RecordListGrouper.HeaderItem) items.get(0)).getExpense());
        assertEquals(10000, ((RecordListGrouper.HeaderItem) items.get(0)).getIncome());
        assertTrue(items.get(1) instanceof RecordListGrouper.RecordItem);
        assertTrue(items.get(2) instanceof RecordListGrouper.RecordItem);
    }

    @Test
    public void groupsRecordsFromDifferentDays() {
        Calendar today = Calendar.getInstance();
        today.set(2026, Calendar.JUNE, 14, 10, 0, 0);
        today.set(Calendar.MILLISECOND, 0);
        long now = today.getTimeInMillis();

        Calendar yesterday = (Calendar) today.clone();
        yesterday.add(Calendar.DAY_OF_MONTH, -1);

        Record todayRecord = new Record(0, 500, 0, "餐饮", 1, "", today.getTimeInMillis());
        Record yesterdayRecord = new Record(0, 300, 1, "交通", 1, "", yesterday.getTimeInMillis());

        List<RecordListGrouper.Item> items = RecordListGrouper.group(
                Arrays.asList(todayRecord, yesterdayRecord),
                now
        );

        // 2 headers + 2 records = 4 items
        assertEquals(4, items.size());
        assertTrue(items.get(0) instanceof RecordListGrouper.HeaderItem);
        assertTrue(items.get(2) instanceof RecordListGrouper.HeaderItem);
    }

    @Test
    public void returnsEmptyListForNullInput() {
        List<RecordListGrouper.Item> items = RecordListGrouper.group(null, 0);
        assertTrue(items.isEmpty());
    }

    @Test
    public void returnsEmptyListForEmptyInput() {
        List<RecordListGrouper.Item> items = RecordListGrouper.group(Collections.emptyList(), 0);
        assertTrue(items.isEmpty());
    }
}
