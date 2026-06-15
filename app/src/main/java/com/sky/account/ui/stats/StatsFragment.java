package com.sky.account.ui.stats;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.github.mikephil.charting.charts.PieChart;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.PercentFormatter;
import com.sky.account.AppApplication;
import com.sky.account.R;
import com.sky.account.data.CategoryIconResolver;
import com.sky.account.data.dao.RecordDao;
import com.sky.account.databinding.FragmentStatsBinding;
import com.sky.account.util.AppExecutors;
import com.sky.account.util.CurrencyFormatter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.TimeZone;
import java.util.concurrent.ExecutorService;

public class StatsFragment extends Fragment {

    private FragmentStatsBinding binding;
    private RecordDao recordDao;
    private ExecutorService executor;
    private boolean viewCreated = false;

    // 0 = 月度, 1 = 年度
    private int statsMode = 0;
    private Calendar currentPeriod = Calendar.getInstance();

    // 饼图颜色
    private static final int[] PIE_COLORS = {
            Color.parseColor("#3B82F6"), // 蓝
            Color.parseColor("#EF4444"), // 红
            Color.parseColor("#10B981"), // 绿
            Color.parseColor("#F59E0B"), // 黄
            Color.parseColor("#8B5CF6"), // 紫
            Color.parseColor("#EC4899"), // 粉
            Color.parseColor("#06B6D4"), // 青
            Color.parseColor("#F97316"), // 橙
            Color.parseColor("#6366F1"), // 靛
            Color.parseColor("#84CC16"), // 柠檬绿
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentStatsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        AppApplication app = (AppApplication) requireActivity().getApplication();
        recordDao = app.getDatabase().recordDao();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
        executor = AppExecutors.newSingleThreadExecutor();
        viewCreated = true;

        if (savedInstanceState != null) {
            statsMode = savedInstanceState.getInt("statsMode", 0);
            long savedPeriod = savedInstanceState.getLong("currentPeriod", -1);
            if (savedPeriod >= 0) {
                currentPeriod.setTimeInMillis(savedPeriod);
            }
        }

        setupToggle();
        setupPeriodSelector();
        updatePeriodText();
        loadData();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("statsMode", statsMode);
        outState.putLong("currentPeriod", currentPeriod.getTimeInMillis());
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewCreated) {
            viewCreated = false;
        } else {
            loadData();
        }
    }

    private void setupToggle() {
        binding.toggleStatsType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            if (checkedId == R.id.btnMonthly) {
                statsMode = 0;
            } else {
                statsMode = 1;
            }
            updatePeriodText();
            loadData();
        });
    }

    private void setupPeriodSelector() {
        binding.btnPrev.setOnClickListener(v -> {
            if (statsMode == 0) {
                currentPeriod.add(Calendar.MONTH, -1);
            } else {
                currentPeriod.add(Calendar.YEAR, -1);
            }
            updatePeriodText();
            loadData();
        });
        binding.btnNext.setOnClickListener(v -> {
            if (statsMode == 0) {
                currentPeriod.add(Calendar.MONTH, 1);
            } else {
                currentPeriod.add(Calendar.YEAR, 1);
            }
            updatePeriodText();
            loadData();
        });
    }

    private void updatePeriodText() {
        if (statsMode == 0) {
            int year = currentPeriod.get(Calendar.YEAR);
            int month = currentPeriod.get(Calendar.MONTH) + 1;
            binding.tvPeriod.setText(getString(R.string.stats_month_format, year, month));
        } else {
            int year = currentPeriod.get(Calendar.YEAR);
            binding.tvPeriod.setText(getString(R.string.stats_year_format, year));
        }
    }

    private long[] getTimeRange() {
        Calendar start = (Calendar) currentPeriod.clone();
        Calendar end = (Calendar) currentPeriod.clone();

        if (statsMode == 0) {
            // 月度
            start.set(Calendar.DAY_OF_MONTH, 1);
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.set(Calendar.MILLISECOND, 0);

            end.set(Calendar.DAY_OF_MONTH, 1);
            end.add(Calendar.MONTH, 1);
            end.set(Calendar.HOUR_OF_DAY, 0);
            end.set(Calendar.MINUTE, 0);
            end.set(Calendar.SECOND, 0);
            end.set(Calendar.MILLISECOND, 0);
        } else {
            // 年度
            start.set(Calendar.MONTH, Calendar.JANUARY);
            start.set(Calendar.DAY_OF_MONTH, 1);
            start.set(Calendar.HOUR_OF_DAY, 0);
            start.set(Calendar.MINUTE, 0);
            start.set(Calendar.SECOND, 0);
            start.set(Calendar.MILLISECOND, 0);

            end.set(Calendar.MONTH, Calendar.JANUARY);
            end.set(Calendar.DAY_OF_MONTH, 1);
            end.add(Calendar.YEAR, 1);
            end.set(Calendar.HOUR_OF_DAY, 0);
            end.set(Calendar.MINUTE, 0);
            end.set(Calendar.SECOND, 0);
            end.set(Calendar.MILLISECOND, 0);
        }

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }

    private void loadData() {
        long[] range = getTimeRange();
        long startTime = range[0];
        long endTime = range[1];

        executor.execute(() -> {
            RecordDao.MonthlySummary summary = recordDao.getMonthlySummary(startTime, endTime);
            List<RecordDao.CategorySummary> categorySummaries = recordDao.getCategorySummary(startTime, endTime);

            // 使用本地时区统计有支出的天数（修复 UTC 天数统计不准的问题）
            List<Long> expenseTimestamps = recordDao.getExpenseTimestamps(startTime, endTime);
            Set<Long> distinctDays = new HashSet<>();
            TimeZone tz = TimeZone.getDefault();
            for (Long ts : expenseTimestamps) {
                distinctDays.add((ts + tz.getOffset(ts)) / 86400000L);
            }
            int expenseDays = distinctDays.size();

            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                if (binding == null || !isAdded()) return;
                updateUI(summary, categorySummaries, expenseDays, startTime, endTime);
            });
        });
    }

    private void updateUI(RecordDao.MonthlySummary summary, List<RecordDao.CategorySummary> categorySummaries,
                          int expenseDays, long startTime, long endTime) {
        boolean hasData = summary != null && summary.count > 0;

        binding.layoutEmpty.setVisibility(hasData ? View.GONE : View.VISIBLE);
        binding.layoutContent.setVisibility(hasData ? View.VISIBLE : View.GONE);

        if (!hasData) {
            binding.pieChartExpense.clear();
            binding.pieChartIncome.clear();
            binding.layoutExpenseLegend.removeAllViews();
            binding.layoutIncomeLegend.removeAllViews();
            return;
        }

        // 汇总数据
        binding.tvIncome.setText(CurrencyFormatter.formatYuan(summary.income));
        binding.tvExpense.setText(CurrencyFormatter.formatYuan(summary.expense));
        long net = summary.income - summary.expense;
        binding.tvNetIncome.setText(CurrencyFormatter.formatYuan(net));
        binding.tvRecordCount.setText(getString(R.string.stats_record_count, summary.count));

        // 日均支出（仅月度模式显示）
        if (statsMode == 0) {
            int daysInMonth = currentPeriod.getActualMaximum(Calendar.DAY_OF_MONTH);
            double dailyAvgYuan = daysInMonth > 0 ? summary.expense / 100.0 / daysInMonth : 0;
            binding.tvDailyAvg.setText(getString(R.string.stats_daily_avg_expense) +
                    " " + String.format(Locale.CHINA, "¥%.2f", dailyAvgYuan));
            binding.tvDailyAvg.setVisibility(View.VISIBLE);
        } else {
            // 年度模式：显示有记录天数的日均
            double dailyAvgYuan = expenseDays > 0 ? summary.expense / 100.0 / expenseDays : 0;
            binding.tvDailyAvg.setText(getString(R.string.stats_daily_avg_expense) +
                    " " + String.format(Locale.CHINA, "¥%.2f", dailyAvgYuan));
            binding.tvDailyAvg.setVisibility(View.VISIBLE);
        }

        // 分离支出和收入分类
        List<RecordDao.CategorySummary> expenseCategories = new ArrayList<>();
        List<RecordDao.CategorySummary> incomeCategories = new ArrayList<>();
        if (categorySummaries == null) {
            binding.pieChartExpense.clear();
            binding.pieChartIncome.clear();
            binding.layoutExpenseLegend.removeAllViews();
            binding.layoutIncomeLegend.removeAllViews();
            binding.cardExpenseChart.setVisibility(View.GONE);
            binding.tvExpenseChartTitle.setVisibility(View.GONE);
            binding.cardIncomeChart.setVisibility(View.GONE);
            binding.tvIncomeChartTitle.setVisibility(View.GONE);
            return;
        }
        for (RecordDao.CategorySummary cs : categorySummaries) {
            if (cs.type == 0) {
                expenseCategories.add(cs);
            } else {
                incomeCategories.add(cs);
            }
        }

        // 支出饼图
        if (!expenseCategories.isEmpty()) {
            binding.cardExpenseChart.setVisibility(View.VISIBLE);
            binding.tvExpenseChartTitle.setVisibility(View.VISIBLE);
            setupPieChart(binding.pieChartExpense, expenseCategories, summary.expense, true);
            setupLegend(binding.layoutExpenseLegend, expenseCategories, summary.expense);
        } else {
            binding.cardExpenseChart.setVisibility(View.GONE);
            binding.tvExpenseChartTitle.setVisibility(View.GONE);
        }

        // 收入饼图
        if (!incomeCategories.isEmpty()) {
            binding.cardIncomeChart.setVisibility(View.VISIBLE);
            binding.tvIncomeChartTitle.setVisibility(View.VISIBLE);
            setupPieChart(binding.pieChartIncome, incomeCategories, summary.income, false);
            setupLegend(binding.layoutIncomeLegend, incomeCategories, summary.income);
        } else {
            binding.cardIncomeChart.setVisibility(View.GONE);
            binding.tvIncomeChartTitle.setVisibility(View.GONE);
        }
    }

    private void setupPieChart(PieChart chart, List<RecordDao.CategorySummary> categories, long total, boolean isExpense) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (int i = 0; i < categories.size(); i++) {
            RecordDao.CategorySummary cs = categories.get(i);
            float percent = total > 0 ? (float) ((double) cs.total / total * 100) : 0;
            String label = cs.categoryName != null ? cs.categoryName : "";
            entries.add(new PieEntry(percent, label));
            colors.add(PIE_COLORS[i % PIE_COLORS.length]);
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(11f);
        dataSet.setValueTextColor(Color.WHITE);
        dataSet.setSliceSpace(2f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(chart));

        chart.setData(data);
        chart.setUsePercentValues(true);
        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(45f);
        chart.setTransparentCircleRadius(50f);
        chart.setHoleColor(requireContext().getColor(R.color.card_background));
        chart.setCenterText(isExpense ? getString(R.string.stats_expense_ratio) : getString(R.string.stats_income_ratio));
        chart.setCenterTextSize(14f);
        chart.setCenterTextColor(requireContext().getColor(R.color.chart_center_text));
        chart.getLegend().setEnabled(false);
        chart.setEntryLabelColor(Color.TRANSPARENT);
        chart.animateY(800);
        chart.invalidate();
    }

    private void setupLegend(LinearLayout container, List<RecordDao.CategorySummary> categories, long total) {
        container.removeAllViews();

        for (int i = 0; i < categories.size(); i++) {
            RecordDao.CategorySummary cs = categories.get(i);
            float percent = total > 0 ? (float) ((double) cs.total / total * 100) : 0;
            int color = PIE_COLORS[i % PIE_COLORS.length];

            LinearLayout row = new LinearLayout(requireContext());
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(0, dp(6), 0, dp(6));

            // 颜色指示器
            View colorDot = new View(requireContext());
            LinearLayout.LayoutParams dotParams = new LinearLayout.LayoutParams(dp(12), dp(12));
            dotParams.setMarginEnd(dp(8));
            colorDot.setLayoutParams(dotParams);
            colorDot.setBackground(createCircleDrawable(color));
            row.addView(colorDot);

            // 分类图标
            ImageView icon = new ImageView(requireContext());
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(20), dp(20));
            iconParams.setMarginEnd(dp(6));
            icon.setLayoutParams(iconParams);
            icon.setImageResource(CategoryIconResolver.resolve(
                    cs.type,
                    cs.categoryId,
                    cs.categoryName,
                    cs.categoryIcon
            ));
            row.addView(icon);

            // 分类名
            TextView name = new TextView(requireContext());
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1);
            name.setLayoutParams(nameParams);
            name.setText(cs.categoryName != null ? cs.categoryName : "");
            name.setTextSize(14);
            name.setTextColor(requireContext().getColor(R.color.chart_legend_text));
            row.addView(name);

            // 百分比
            TextView percentTv = new TextView(requireContext());
            percentTv.setText(String.format(Locale.CHINA, "%.1f%%", percent));
            percentTv.setTextSize(13);
            percentTv.setTextColor(requireContext().getColor(R.color.chart_legend_percent));
            percentTv.setPadding(0, 0, dp(8), 0);
            row.addView(percentTv);

            // 金额
            TextView amountTv = new TextView(requireContext());
            amountTv.setText(CurrencyFormatter.formatYuan(cs.total));
            amountTv.setTextSize(14);
            amountTv.setTextColor(requireContext().getColor(R.color.chart_legend_text));
            amountTv.setTypeface(null, Typeface.BOLD);
            row.addView(amountTv);

            container.addView(row);

            // 分割线（最后一行不加）
            if (i < categories.size() - 1) {
                View divider = new View(requireContext());
                divider.setLayoutParams(new LinearLayout.LayoutParams(
                        LinearLayout.LayoutParams.MATCH_PARENT, dp(1)));
                divider.setBackgroundColor(requireContext().getColor(R.color.chart_legend_divider));
                container.addView(divider);
            }
        }
    }

    private android.graphics.drawable.Drawable createCircleDrawable(int color) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private int dp(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
        binding = null;
    }
}
