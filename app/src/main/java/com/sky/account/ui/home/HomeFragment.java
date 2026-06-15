package com.sky.account.ui.home;

import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;

import com.sky.account.AppApplication;
import com.sky.account.R;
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

        // 快捷分类点击 → 跳转新增记账
        View.OnClickListener quickAddListener = v -> {
            int categoryId = -1;
            int id = v.getId();
            if (id == R.id.card_dining) categoryId = 0;
            else if (id == R.id.card_transport) categoryId = 1;
            else if (id == R.id.card_shopping) categoryId = 2;
            else if (id == R.id.card_daily) categoryId = 4;

            Bundle args = new Bundle();
            args.putLong("recordId", -1);
            args.putLong("categoryId", categoryId);
            Navigation.findNavController(v).navigate(R.id.action_home_to_add, args);
        };

        binding.cardDining.setOnClickListener(quickAddListener);
        binding.cardTransport.setOnClickListener(quickAddListener);
        binding.cardShopping.setOnClickListener(quickAddListener);
        binding.cardDaily.setOnClickListener(quickAddListener);
    }

    @Override
    public void onResume() {
        super.onResume();
        loadSummary();
    }

    private void loadSummary() {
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
            long monthStartTime = monthStart.getTimeInMillis();
            monthStart.add(Calendar.MONTH, 1);
            long monthEndTime = monthStart.getTimeInMillis();

            RecordDao dao = db.recordDao();
            RecordDao.MonthlySummary todaySummary = dao.getMonthlySummary(todayStart, todayEnd);
            RecordDao.MonthlySummary monthSummary = dao.getMonthlySummary(monthStartTime, monthEndTime);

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
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
        binding = null;
    }
}
