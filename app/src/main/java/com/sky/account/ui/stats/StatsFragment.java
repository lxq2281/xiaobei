package com.sky.account.ui.stats;

import android.app.Activity;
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
import com.github.mikephil.charting.formatter.ValueFormatter;
import com.github.mikephil.charting.highlight.Highlight;
import com.github.mikephil.charting.listener.OnChartValueSelectedListener;
import com.sky.account.AppApplication;
import com.sky.account.R;
import com.sky.account.data.BudgetManager;
import com.sky.account.data.CategoryChartSliceBuilder;
import com.sky.account.data.CategoryIconResolver;
import com.sky.account.data.CategorySummaryNormalizer;
import com.sky.account.data.LegendProgressScale;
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

    private static final int MAX_VISIBLE_CHART_CATEGORIES = 5;
    private static final int OTHER_CHART_COLOR = Color.parseColor("#A8A29E");
    private static final int[] EXPENSE_PIE_COLORS = {
            Color.parseColor("#D85C51"),
            Color.parseColor("#C08A55"),
            Color.parseColor("#D6A33D"),
            Color.parseColor("#A66B3F"),
            Color.parseColor("#8B6F55")
    };
    private static final int[] INCOME_PIE_COLORS = {
            Color.parseColor("#2D946A"),
            Color.parseColor("#3AA68F"),
            Color.parseColor("#6BAF7A"),
            Color.parseColor("#4F8C6D"),
            Color.parseColor("#7AA95C")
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
            executor.shutdown();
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

    private long[] getTimeRange(int mode) {
        return computeTimeRange(currentPeriod, mode);
    }

    /** 获取上一期的时间范围（用于环比计算） */
    private long[] getPreviousTimeRange(int mode) {
        Calendar prev = (Calendar) currentPeriod.clone();
        if (mode == 0) {
            prev.add(Calendar.MONTH, -1);
        } else {
            prev.add(Calendar.YEAR, -1);
        }
        return computeTimeRange(prev, mode);
    }

    /** 根据给定 Calendar 和指定 mode 计算起止时间戳 */
    private long[] computeTimeRange(Calendar period, int mode) {
        Calendar start = (Calendar) period.clone();
        Calendar end = (Calendar) period.clone();

        if (mode == 0) {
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

    /** 获取当前月份的预算（单位：分），未设置返回 -1 */
    private long getBudget() {
        return BudgetManager.getBudget(requireContext(), currentPeriod);
    }

    private void saveBudget(long amountFen) {
        BudgetManager.saveBudget(requireContext(), currentPeriod, amountFen);
    }

    private void clearBudget() {
        BudgetManager.clearBudget(requireContext(), currentPeriod);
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

        androidx.appcompat.app.AlertDialog dialog = new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.budget_dialog_title)
                .setView(input)
                .setPositiveButton(R.string.confirm, null)
                .setNegativeButton(R.string.cancel, null)
                .show();

        dialog.getButton(androidx.appcompat.app.AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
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
            dialog.dismiss();
        });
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
            binding.tvBudgetStatus.setTextColor(requireContext().getColor(R.color.budget_progress));
        }
    }

    private void loadData() {
        final int mode = statsMode;
        long[] range = getTimeRange(mode);
        long startTime = range[0];
        long endTime = range[1];

        long[] prevRange = getPreviousTimeRange(mode);

        executor.execute(() -> {
            RecordDao.MonthlySummary summary = recordDao.getMonthlySummary(startTime, endTime);
            List<RecordDao.CategorySummary> categorySummaries = CategorySummaryNormalizer.merge(
                    recordDao.getCategorySummary(startTime, endTime));
            RecordDao.MonthlySummary prevSummary = recordDao.getMonthlySummary(prevRange[0], prevRange[1]);

            Activity activity = getActivity();
            if (activity == null) return;
            activity.runOnUiThread(() -> {
                if (!isAdded() || binding == null) return;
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
            List<CategoryChartSliceBuilder.ChartSlice> expenseSlices = CategoryChartSliceBuilder.build(
                    expenseCategories,
                    MAX_VISIBLE_CHART_CATEGORIES,
                    getString(R.string.stats_other_category)
            );
            setupPieChart(binding.pieChartExpense, binding.layoutExpenseLegend, expenseSlices, summary.expense, true);
        } else {
            binding.cardExpenseChart.setVisibility(View.GONE);
            binding.tvExpenseChartTitle.setVisibility(View.GONE);
        }

        // 收入饼图
        if (!incomeCategories.isEmpty()) {
            binding.cardIncomeChart.setVisibility(View.VISIBLE);
            binding.tvIncomeChartTitle.setVisibility(View.VISIBLE);
            List<CategoryChartSliceBuilder.ChartSlice> incomeSlices = CategoryChartSliceBuilder.build(
                    incomeCategories,
                    MAX_VISIBLE_CHART_CATEGORIES,
                    getString(R.string.stats_other_category)
            );
            setupPieChart(binding.pieChartIncome, binding.layoutIncomeLegend, incomeSlices, summary.income, false);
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

    private void setupPieChart(PieChart chart, LinearLayout legendContainer,
                               List<CategoryChartSliceBuilder.ChartSlice> slices,
                               long total, boolean isExpense) {
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        for (int i = 0; i < slices.size(); i++) {
            CategoryChartSliceBuilder.ChartSlice slice = slices.get(i);
            entries.add(new PieEntry(slice.total, slice.name, slice));
            colors.add(resolveSliceColor(i, isExpense, slice.isOther));
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setValueTextSize(12f);
        dataSet.setValueTextColor(requireContext().getColor(R.color.chart_legend_percent));
        dataSet.setSliceSpace(1.5f);
        dataSet.setSelectionShift(dp(8));
        dataSet.setDrawValues(true);
        dataSet.setXValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        dataSet.setYValuePosition(PieDataSet.ValuePosition.OUTSIDE_SLICE);
        dataSet.setUsingSliceColorAsValueLineColor(true);
        dataSet.setValueLineWidth(1.2f);
        dataSet.setValueLinePart1OffsetPercentage(86f);
        dataSet.setValueLinePart1Length(0.34f);
        dataSet.setValueLinePart2Length(0.32f);
        dataSet.setValueLineVariableLength(true);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new ValueFormatter() {
            @Override
            public String getPieLabel(float value, PieEntry pieEntry) {
                if (total <= 0 || value / total < 0.025f) {
                    return "";
                }
                return pieEntry.getLabel() + " " + getString(R.string.stats_percent_format, value / total * 100f);
            }
        });

        chart.setData(data);
        chart.setUsePercentValues(false);
        chart.getDescription().setEnabled(false);
        chart.setDrawHoleEnabled(true);
        chart.setHoleRadius(47f);
        chart.setTransparentCircleRadius(0f);
        chart.setHoleColor(requireContext().getColor(R.color.card_background));
        chart.setCenterText(getString(isExpense ? R.string.expense : R.string.income)
                + "\n" + CurrencyFormatter.formatYuan(total));
        chart.setCenterTextColor(requireContext().getColor(R.color.chart_center_text));
        chart.setCenterTextSize(12f);
        chart.setCenterTextTypeface(Typeface.DEFAULT_BOLD);
        chart.getLegend().setEnabled(false);
        chart.setDrawEntryLabels(false);
        chart.setRotationEnabled(false);
        chart.setHighlightPerTapEnabled(true);
        chart.setExtraOffsets(34f, 12f, 34f, 12f);
        chart.setMinAngleForSlices(4f);
        chart.animateY(420);
        chart.highlightValue((Highlight) null, false);
        setupLegend(legendContainer, chart, slices, total, isExpense);
        chart.setOnChartValueSelectedListener(new OnChartValueSelectedListener() {
            @Override
            public void onValueSelected(com.github.mikephil.charting.data.Entry e, Highlight h) {
                syncLegendHighlight(legendContainer, (int) h.getX(), true);
            }

            @Override
            public void onNothingSelected() {
                syncLegendHighlight(legendContainer, -1, false);
            }
        });
        chart.invalidate();
    }

    private void setupLegend(LinearLayout container, PieChart chart,
                             List<CategoryChartSliceBuilder.ChartSlice> slices,
                             long total, boolean isExpense) {
        container.removeAllViews();

        for (int i = 0; i < slices.size(); i++) {
            CategoryChartSliceBuilder.ChartSlice slice = slices.get(i);
            int color = resolveSliceColor(i, isExpense, slice.isOther);
            float percent = total > 0 ? (float) slice.total / total * 100f : 0f;
            float progressRatio = LegendProgressScale.fromTotals(slice.total, total);

            LinearLayout card = new LinearLayout(requireContext());
            card.setOrientation(LinearLayout.VERTICAL);
            card.setClickable(true);
            card.setFocusable(true);
            card.setBackground(createLegendRowBackground(false));
            card.setPadding(dp(10), dp(10), dp(10), dp(10));
            LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            if (i > 0) {
                cardParams.topMargin = dp(8);
            }
            card.setLayoutParams(cardParams);
            card.setTag(i);

            LinearLayout header = new LinearLayout(requireContext());
            header.setOrientation(LinearLayout.HORIZONTAL);
            header.setGravity(Gravity.CENTER_VERTICAL);

            TextView rank = new TextView(requireContext());
            LinearLayout.LayoutParams rankParams = new LinearLayout.LayoutParams(dp(24),
                    LinearLayout.LayoutParams.WRAP_CONTENT);
            rankParams.setMarginEnd(dp(8));
            rank.setLayoutParams(rankParams);
            rank.setText(String.valueOf(i + 1));
            rank.setTextSize(18);
            rank.setFontFeatureSettings("tnum");
            rank.setTextColor(requireContext().getColor(R.color.chart_legend_percent));
            header.addView(rank);

            ImageView icon = new ImageView(requireContext());
            LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp(30), dp(30));
            iconParams.setMarginEnd(dp(14));
            icon.setLayoutParams(iconParams);
            icon.setImageResource(resolveSliceIcon(slice));
            icon.setColorFilter(requireContext().getColor(R.color.chart_legend_text));
            header.addView(icon);

            TextView name = new TextView(requireContext());
            LinearLayout.LayoutParams nameParams = new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f);
            name.setLayoutParams(nameParams);
            name.setText(slice.name);
            name.setTextSize(17);
            name.setTypeface(null, Typeface.BOLD);
            name.setTextColor(requireContext().getColor(R.color.chart_legend_text));
            header.addView(name);

            TextView percentTv = new TextView(requireContext());
            percentTv.setText(getString(R.string.stats_percent_format, percent));
            percentTv.setTextSize(15);
            percentTv.setFontFeatureSettings("tnum");
            percentTv.setTextColor(requireContext().getColor(R.color.chart_legend_percent));
            header.addView(percentTv);

            card.addView(header);

            FrameLayout progressWrap = new FrameLayout(requireContext());
            LinearLayout.LayoutParams trackParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT, dp(6));
            trackParams.topMargin = dp(10);
            progressWrap.setLayoutParams(trackParams);
            progressWrap.setBackground(createRoundedRectDrawable(
                    requireContext().getColor(R.color.chart_legend_progress_track), 999));
            View progressFill = new View(requireContext());
            progressFill.setBackground(createRoundedRectDrawable(color, 999));
            FrameLayout.LayoutParams fillParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
            );
            progressFill.setLayoutParams(fillParams);
            progressFill.setPivotX(0f);
            progressFill.setScaleX(progressRatio);
            progressWrap.addView(progressFill);
            card.addView(progressWrap);

            LinearLayout footer = new LinearLayout(requireContext());
            footer.setOrientation(LinearLayout.HORIZONTAL);
            footer.setGravity(Gravity.CENTER_VERTICAL);
            LinearLayout.LayoutParams footerParams = new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            );
            footerParams.topMargin = dp(10);
            footer.setLayoutParams(footerParams);

            TextView hint = new TextView(requireContext());
            hint.setLayoutParams(new LinearLayout.LayoutParams(0,
                    LinearLayout.LayoutParams.WRAP_CONTENT, 1f));
            hint.setText(i == 0 ? getString(R.string.stats_top_category_hint) : "");
            hint.setTextSize(12);
            hint.setTextColor(requireContext().getColor(R.color.chart_legend_percent));
            footer.addView(hint);

            TextView amountTv = new TextView(requireContext());
            amountTv.setText(CurrencyFormatter.formatYuan(slice.total));
            amountTv.setTextSize(17);
            amountTv.setTypeface(null, Typeface.BOLD);
            amountTv.setFontFeatureSettings("tnum");
            amountTv.setTextColor(requireContext().getColor(R.color.chart_legend_text));
            footer.addView(amountTv);

            card.addView(footer);

            card.setOnClickListener(v -> {
                int sliceIndex = (int) v.getTag();
                chart.highlightValue(sliceIndex, 0, true);
            });

            container.addView(card);
        }
    }

    private int resolveSliceColor(int index, boolean isExpense, boolean isOther) {
        if (isOther) {
            return OTHER_CHART_COLOR;
        }
        int[] palette = isExpense ? EXPENSE_PIE_COLORS : INCOME_PIE_COLORS;
        return palette[index % palette.length];
    }

    private int resolveSliceIcon(CategoryChartSliceBuilder.ChartSlice slice) {
        if (slice.isOther) {
            return R.drawable.ic_more_horiz;
        }
        return CategoryIconResolver.resolve(
                slice.type,
                slice.categoryId,
                slice.name,
                slice.iconRes
        );
    }

    private void syncLegendHighlight(LinearLayout container, int activeIndex, boolean keepActive) {
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);
            Object tag = child.getTag();
            if (!(tag instanceof Integer)) {
                continue;
            }
            boolean active = keepActive && ((Integer) tag) == activeIndex;
            child.setBackground(createLegendRowBackground(active));
        }
    }

    private android.graphics.drawable.Drawable createCircleDrawable(int color) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setShape(android.graphics.drawable.GradientDrawable.OVAL);
        drawable.setColor(color);
        return drawable;
    }

    private android.graphics.drawable.Drawable createRoundedRectDrawable(int color, int radiusDp) {
        android.graphics.drawable.GradientDrawable drawable = new android.graphics.drawable.GradientDrawable();
        drawable.setShape(android.graphics.drawable.GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(radiusDp));
        drawable.setColor(color);
        return drawable;
    }

    private android.graphics.drawable.Drawable createLegendRowBackground(boolean active) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setShape(GradientDrawable.RECTANGLE);
        drawable.setCornerRadius(dp(12));
        drawable.setColor(requireContext().getColor(active
                ? R.color.chart_legend_active_bg
                : R.color.chart_legend_row_bg));
        drawable.setStroke(dp(active ? 1 : 0), requireContext().getColor(active
                ? R.color.chart_legend_active_stroke
                : R.color.chart_legend_row_bg));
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
