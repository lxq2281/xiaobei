package com.sky.account.ui.stats;

import android.app.Activity;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;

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
import java.util.List;
import java.util.Locale;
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
        setupBudgetClick();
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
        return computeTimeRange(currentPeriod);
    }

    /** 获取上一期的时间范围（用于环比计算） */
    private long[] getPreviousTimeRange() {
        Calendar prev = (Calendar) currentPeriod.clone();
        if (statsMode == 0) {
            prev.add(Calendar.MONTH, -1);
        } else {
            prev.add(Calendar.YEAR, -1);
        }
        return computeTimeRange(prev);
    }

    /** 根据给定 Calendar 和当前 statsMode 计算起止时间戳 */
    private long[] computeTimeRange(Calendar period) {
        Calendar start = (Calendar) period.clone();
        Calendar end = (Calendar) period.clone();

        if (statsMode == 0) {
            start.set(Calendar.DAY_OF_MONTH, 1);
            clearTimeFields(start);

            end.set(Calendar.DAY_OF_MONTH, 1);
            end.add(Calendar.MONTH, 1);
            clearTimeFields(end);
        } else {
            start.set(Calendar.MONTH, Calendar.JANUARY);
            start.set(Calendar.DAY_OF_MONTH, 1);
            clearTimeFields(start);

            end.set(Calendar.MONTH, Calendar.JANUARY);
            end.set(Calendar.DAY_OF_MONTH, 1);
            end.add(Calendar.YEAR, 1);
            clearTimeFields(end);
        }

        return new long[]{start.getTimeInMillis(), end.getTimeInMillis()};
    }

    private void clearTimeFields(Calendar cal) {
        cal.set(Calendar.HOUR_OF_DAY, 0);
        cal.set(Calendar.MINUTE, 0);
        cal.set(Calendar.SECOND, 0);
        cal.set(Calendar.MILLISECOND, 0);
    }

    // ========== 预算管理 ==========

    private String getBudgetKey() {
        int year = currentPeriod.get(Calendar.YEAR);
        int month = currentPeriod.get(Calendar.MONTH) + 1;
        return String.format(Locale.US, "budget_%d_%02d", year, month);
    }

    /** 获取当前月份的预算（单位：分），未设置返回 -1 */
    private long getBudget() {
        SharedPreferences prefs = requireContext().getSharedPreferences("budgets", 0);
        return prefs.getLong(getBudgetKey(), -1);
    }

    private void saveBudget(long amountFen) {
        requireContext().getSharedPreferences("budgets", 0)
                .edit().putLong(getBudgetKey(), amountFen).apply();
    }

    private void clearBudget() {
        requireContext().getSharedPreferences("budgets", 0)
                .edit().remove(getBudgetKey()).apply();
    }

    private void setupBudgetClick() {
        View.OnClickListener listener = v -> showBudgetDialog();
        binding.layoutBudget.setOnClickListener(listener);
        binding.tvBudgetSet.setOnClickListener(listener);
    }

    private void showBudgetDialog() {
        EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setHint(R.string.budget_dialog_hint);

        // 设置内边距
        int hPad = dp(20);
        int vPad = dp(8);
        input.setPadding(hPad, vPad, hPad, vPad);

        // 如果已有预算，预填当前值
        long currentBudget = getBudget();
        if (currentBudget > 0) {
            input.setText(String.format(Locale.CHINA, "%.2f", currentBudget / 100.0));
            input.selectAll();
        }

        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.budget_dialog_title)
                .setView(input)
                .setPositiveButton(R.string.confirm, (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (text.isEmpty()) {
                        clearBudget();
                        Toast.makeText(requireContext(), R.string.budget_cleared, Toast.LENGTH_SHORT).show();
                    } else {
                        try {
                            double yuan = Double.parseDouble(text);
                            if (yuan <= 0) {
                                clearBudget();
                                Toast.makeText(requireContext(), R.string.budget_cleared, Toast.LENGTH_SHORT).show();
                            } else {
                                long fen = Math.round(yuan * 100);
                                saveBudget(fen);
                                Toast.makeText(requireContext(), R.string.budget_saved, Toast.LENGTH_SHORT).show();
                            }
                        } catch (NumberFormatException e) {
                            Toast.makeText(requireContext(), R.string.amount_invalid, Toast.LENGTH_SHORT).show();
                            return;
                        }
                    }
                    // 刷新预算 UI（不需要重新查询数据库）
                    loadData();
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    /** 更新预算进度 UI，仅月度模式有效 */
    private void updateBudgetUI(long expenseFen) {
        if (statsMode == 1) {
            // 年度模式：隐藏预算
            binding.layoutBudget.setVisibility(View.GONE);
            binding.tvBudgetSet.setVisibility(View.GONE);
            return;
        }

        long budgetFen = getBudget();
        if (budgetFen <= 0) {
            // 未设置预算
            binding.layoutBudget.setVisibility(View.GONE);
            binding.tvBudgetSet.setVisibility(View.VISIBLE);
            return;
        }

        binding.layoutBudget.setVisibility(View.VISIBLE);
        binding.tvBudgetSet.setVisibility(View.GONE);

        // 进度百分比
        int progress = (int) Math.min(100, Math.round((double) expenseFen / budgetFen * 100));
        binding.progressBudget.setProgress(progress);

        // 进度条颜色（只给进度层着色，背景保持灰色）
        int colorRes;
        if (progress >= 100) {
            colorRes = R.color.budget_over;
        } else if (progress >= 80) {
            colorRes = R.color.budget_warning;
        } else {
            colorRes = R.color.budget_progress;
        }
        android.graphics.drawable.Drawable progressDrawable = binding.progressBudget.getProgressDrawable();
        if (progressDrawable instanceof android.graphics.drawable.LayerDrawable) {
            android.graphics.drawable.Drawable progressLayer =
                    ((android.graphics.drawable.LayerDrawable) progressDrawable)
                            .findDrawableByLayerId(android.R.id.progress);
            if (progressLayer != null) {
                progressLayer.setTint(requireContext().getColor(colorRes));
            }
        }

        // 金额信息：已花 xxx / xxx
        binding.tvBudgetInfo.setText(getString(R.string.budget_spent_of,
                CurrencyFormatter.formatYuan(expenseFen),
                CurrencyFormatter.formatYuan(budgetFen)));

        // 状态文字
        if (expenseFen >= budgetFen) {
            long overFen = expenseFen - budgetFen;
            binding.tvBudgetStatus.setText(getString(R.string.budget_over,
                    CurrencyFormatter.formatYuan(overFen)));
            binding.tvBudgetStatus.setTextColor(requireContext().getColor(R.color.budget_over));
        } else if (progress >= 80) {
            binding.tvBudgetStatus.setText(getString(R.string.budget_warning));
            binding.tvBudgetStatus.setTextColor(requireContext().getColor(R.color.budget_warning));
        } else {
            long remainFen = budgetFen - expenseFen;
            binding.tvBudgetStatus.setText(getString(R.string.budget_remaining,
                    CurrencyFormatter.formatYuan(remainFen)));
            binding.tvBudgetStatus.setTextColor(requireContext().getColor(R.color.trend_down));
        }
    }

    private void loadData() {
        long[] range = getTimeRange();
        long startTime = range[0];
        long endTime = range[1];

        long[] prevRange = getPreviousTimeRange();

        executor.execute(() -> {
            RecordDao.MonthlySummary summary = recordDao.getMonthlySummary(startTime, endTime);
            List<RecordDao.CategorySummary> categorySummaries = recordDao.getCategorySummary(startTime, endTime);
            RecordDao.MonthlySummary prevSummary = recordDao.getMonthlySummary(prevRange[0], prevRange[1]);

            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                if (binding == null || !isAdded()) return;
                updateUI(summary, categorySummaries, prevSummary);
            });
        });
    }

    private void updateUI(RecordDao.MonthlySummary summary, List<RecordDao.CategorySummary> categorySummaries,
                          RecordDao.MonthlySummary prevSummary) {
        boolean hasData = summary != null && summary.count > 0;

        binding.layoutEmpty.setVisibility(hasData ? View.GONE : View.VISIBLE);
        binding.layoutContent.setVisibility(hasData ? View.VISIBLE : View.GONE);

        if (!hasData) {
            binding.pieChartExpense.clear();
            binding.pieChartIncome.clear();
            binding.layoutExpenseLegend.removeAllViews();
            binding.layoutIncomeLegend.removeAllViews();
            binding.tvIncomeTrend.setVisibility(View.GONE);
            binding.tvExpenseTrend.setVisibility(View.GONE);
            binding.layoutBudget.setVisibility(View.GONE);
            binding.tvBudgetSet.setVisibility(View.GONE);
            return;
        }

        // 汇总数据
        binding.tvIncome.setText(CurrencyFormatter.formatYuan(summary.income));
        binding.tvExpense.setText(CurrencyFormatter.formatYuan(summary.expense));
        long net = summary.income - summary.expense;
        binding.tvNetIncome.setText(CurrencyFormatter.formatYuan(net));
        binding.tvRecordCount.setText(getString(R.string.stats_record_count, summary.count));

        // 环比趋势
        updateTrend(binding.tvExpenseTrend, summary.expense,
                prevSummary != null ? prevSummary.expense : 0, true);
        updateTrend(binding.tvIncomeTrend, summary.income,
                prevSummary != null ? prevSummary.income : 0, false);

        // 日均/月均支出
        if (statsMode == 0) {
            // 月度模式：日均支出
            Calendar now = Calendar.getInstance();
            int elapsedDays;
            if (currentPeriod.get(Calendar.YEAR) == now.get(Calendar.YEAR)
                    && currentPeriod.get(Calendar.MONTH) == now.get(Calendar.MONTH)) {
                elapsedDays = now.get(Calendar.DAY_OF_MONTH);
            } else if (currentPeriod.after(now)) {
                elapsedDays = 0;
            } else {
                elapsedDays = currentPeriod.getActualMaximum(Calendar.DAY_OF_MONTH);
            }
            double dailyAvgYuan = elapsedDays > 0 ? summary.expense / 100.0 / elapsedDays : 0;
            binding.tvDailyAvg.setText(getString(R.string.stats_daily_avg_expense) +
                    " " + String.format(Locale.CHINA, "¥%.2f", dailyAvgYuan));
            binding.tvDailyAvg.setVisibility(elapsedDays > 0 ? View.VISIBLE : View.GONE);
        } else {
            // 年度模式：月均支出
            Calendar now = Calendar.getInstance();
            int elapsedMonths;
            if (currentPeriod.get(Calendar.YEAR) == now.get(Calendar.YEAR)) {
                elapsedMonths = now.get(Calendar.MONTH) + 1; // 1月=1, 6月=6
            } else if (currentPeriod.after(now)) {
                elapsedMonths = 0;
            } else {
                elapsedMonths = 12;
            }
            double monthlyAvgYuan = elapsedMonths > 0 ? summary.expense / 100.0 / elapsedMonths : 0;
            binding.tvDailyAvg.setText(getString(R.string.stats_monthly_avg_expense) +
                    " " + String.format(Locale.CHINA, "¥%.2f", monthlyAvgYuan));
            binding.tvDailyAvg.setVisibility(elapsedMonths > 0 ? View.VISIBLE : View.GONE);
        }

        // 月度预算
        updateBudgetUI(summary.expense);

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

    /**
     * 更新环比趋势标签
     * @param isExpense true=支出（↑红↓绿），false=收入（↑绿↓红）
     */
    private void updateTrend(TextView trendView, long current, long previous, boolean isExpense) {
        if (previous <= 0 || current <= 0) {
            trendView.setVisibility(View.GONE);
            return;
        }
        double changePercent = (double) (current - previous) / previous * 100;
        if (Math.abs(changePercent) < 0.05) {
            // 变化不足 0.05%，视为持平，不显示
            trendView.setVisibility(View.GONE);
            return;
        }
        boolean isUp = changePercent > 0;
        String percentStr = String.format(Locale.CHINA, "%.1f%%", Math.abs(changePercent));
        String arrow = isUp ? getString(R.string.stats_trend_up, percentStr)
                : getString(R.string.stats_trend_down, percentStr);
        trendView.setText(arrow);

        // 支出↑红（花更多不好），支出↓绿（花更少好）
        // 收入↑绿（赚更多好），收入↓红（赚更少不好）
        boolean isBad = isExpense ? isUp : !isUp;
        trendView.setTextColor(requireContext().getColor(isBad ? R.color.trend_up : R.color.trend_down));
        trendView.setVisibility(View.VISIBLE);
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
