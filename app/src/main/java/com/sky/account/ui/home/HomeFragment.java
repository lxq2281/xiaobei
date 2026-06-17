package com.sky.account.ui.home;

import android.app.Activity;
import android.content.res.ColorStateList;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.LayerDrawable;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.sky.account.AppApplication;
import com.sky.account.R;
import com.sky.account.data.BudgetManager;
import com.sky.account.data.BudgetProgressState;
import com.sky.account.data.db.AppDatabase;
import com.sky.account.data.dao.RecordDao;
import com.sky.account.databinding.FragmentHomeBinding;
import com.sky.account.util.AppExecutors;
import com.sky.account.util.CurrencyFormatter;

import java.util.Calendar;
import java.util.concurrent.ExecutorService;

public class HomeFragment extends Fragment {

    private FragmentHomeBinding binding;
    private AppDatabase db;
    private ExecutorService executor;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = ((AppApplication) requireActivity().getApplication()).getDatabase();
        if (executor != null && !executor.isShutdown()) {
            executor.shutdownNow();
        }
        executor = AppExecutors.newSingleThreadExecutor();

        setupQuickCategories();
    }

    private void setupQuickCategories() {
        bindQuickCategory(binding.cardDining, binding.ivQuickDining, binding.tvQuickDining);
        bindQuickCategory(binding.cardTransport, binding.ivQuickTransport, binding.tvQuickTransport);
        bindQuickCategory(binding.cardShopping, binding.ivQuickShopping, binding.tvQuickShopping);
        bindQuickCategory(binding.cardDaily, binding.ivQuickDaily, binding.tvQuickDaily);

        View.OnClickListener quickAddListener = v -> {
            HomeQuickCategory quickCategory = HomeQuickCategory.findByCardId(v.getId());
            if (quickCategory == null) return;

            Bundle args = new Bundle();
            args.putLong("recordId", -1);
            args.putLong("categoryId", quickCategory.category.id);
            Navigation.findNavController(v).navigate(R.id.action_home_to_add, args);
        };

        binding.cardDining.setOnClickListener(quickAddListener);
        binding.cardTransport.setOnClickListener(quickAddListener);
        binding.cardShopping.setOnClickListener(quickAddListener);
        binding.cardDaily.setOnClickListener(quickAddListener);
    }

    private void bindQuickCategory(View card, ImageView icon, TextView label) {
        HomeQuickCategory quickCategory = HomeQuickCategory.findByCardId(card.getId());
        if (quickCategory == null) return;

        int primary = requireContext().getColor(R.color.primary);
        icon.setImageResource(quickCategory.category.iconRes);
        icon.setImageTintList(ColorStateList.valueOf(primary));
        icon.setContentDescription(quickCategory.category.name);
        label.setText(quickCategory.category.name);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSummary();
    }

    private void loadSummary() {
        android.content.Context appContext = requireContext().getApplicationContext();
        executor.execute(() -> {
            // 今日时间范围
            Calendar today = Calendar.getInstance();
            today.set(Calendar.HOUR_OF_DAY, 0);
            today.set(Calendar.MINUTE, 0);
            today.set(Calendar.SECOND, 0);
            today.set(Calendar.MILLISECOND, 0);
            long todayStart = today.getTimeInMillis();
            today.add(Calendar.DAY_OF_MONTH, 1);
            long todayEnd = today.getTimeInMillis();

            // 本月时间范围
            Calendar monthStart = Calendar.getInstance();
            monthStart.set(Calendar.DAY_OF_MONTH, 1);
            monthStart.set(Calendar.HOUR_OF_DAY, 0);
            monthStart.set(Calendar.MINUTE, 0);
            monthStart.set(Calendar.SECOND, 0);
            monthStart.set(Calendar.MILLISECOND, 0);
            Calendar budgetMonth = (Calendar) monthStart.clone();
            long monthStartTime = monthStart.getTimeInMillis();
            monthStart.add(Calendar.MONTH, 1);
            long monthEndTime = monthStart.getTimeInMillis();

            RecordDao dao = db.recordDao();
            RecordDao.MonthlySummary todaySummary = dao.getMonthlySummary(todayStart, todayEnd);
            RecordDao.MonthlySummary monthSummary = dao.getMonthlySummary(monthStartTime, monthEndTime);
            long budgetFen = BudgetManager.getBudget(appContext, budgetMonth);

            Activity activity = getActivity();
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    if (binding == null || !isAdded()) return;

                    long todayExp = todaySummary != null ? todaySummary.expense : 0;
                    long todayInc = todaySummary != null ? todaySummary.income : 0;
                    binding.tvTodayExpense.setText(CurrencyFormatter.formatYuan(todayExp));
                    binding.tvTodayIncome.setText(CurrencyFormatter.formatYuan(todayInc));
                    binding.tvTodayNet.setText(CurrencyFormatter.formatYuan(todayInc - todayExp));

                    long monthExp = monthSummary != null ? monthSummary.expense : 0;
                    long monthInc = monthSummary != null ? monthSummary.income : 0;
                    binding.tvMonthExpense.setText(CurrencyFormatter.formatYuan(monthExp));
                    binding.tvMonthIncome.setText(CurrencyFormatter.formatYuan(monthInc));
                    binding.tvMonthNet.setText(CurrencyFormatter.formatYuan(monthInc - monthExp));
                    updateHomeBudgetUI(BudgetProgressState.from(budgetFen, monthExp), monthExp, budgetFen);
                });
            }
        });
    }

    private void updateHomeBudgetUI(BudgetProgressState state, long expenseFen, long budgetFen) {
        if (!state.visible) {
            binding.layoutHomeBudget.setVisibility(View.GONE);
            return;
        }

        binding.layoutHomeBudget.setVisibility(View.VISIBLE);
        binding.tvHomeBudgetInfo.setText(getString(R.string.budget_spent_of,
                CurrencyFormatter.formatYuan(expenseFen),
                CurrencyFormatter.formatYuan(budgetFen)));
        binding.progressHomeBudget.setProgress(state.progress);

        int colorRes;
        switch (state.status) {
            case OVER:
                colorRes = R.color.budget_over;
                binding.tvHomeBudgetStatus.setText(getString(R.string.budget_over,
                        CurrencyFormatter.formatYuan(state.overFen)));
                break;
            case WARNING:
                colorRes = R.color.budget_warning;
                binding.tvHomeBudgetStatus.setText(R.string.budget_warning);
                break;
            case NORMAL:
            default:
                colorRes = R.color.budget_progress;
                binding.tvHomeBudgetStatus.setText(getString(R.string.budget_remaining,
                        CurrencyFormatter.formatYuan(state.remainingFen)));
                break;
        }

        binding.tvHomeBudgetStatus.setTextColor(requireContext().getColor(colorRes));
        tintProgress(binding.progressHomeBudget.getProgressDrawable(), colorRes);
    }

    private void tintProgress(Drawable progressDrawable, int colorRes) {
        if (progressDrawable instanceof LayerDrawable) {
            Drawable progressLayer = ((LayerDrawable) progressDrawable)
                    .findDrawableByLayerId(android.R.id.progress);
            if (progressLayer != null) {
                progressLayer.setTint(requireContext().getColor(colorRes));
            }
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
        binding = null;
    }
}
