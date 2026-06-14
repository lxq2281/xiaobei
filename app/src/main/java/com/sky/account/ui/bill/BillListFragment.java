package com.sky.account.ui.bill;

import android.app.AlertDialog;
import android.app.Activity;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.sky.account.AppApplication;
import com.sky.account.R;
import com.sky.account.data.dao.RecordDao;
import com.sky.account.data.db.AppDatabase;
import com.sky.account.data.model.Record;
import com.sky.account.databinding.FragmentBillListBinding;
import com.sky.account.util.AppExecutors;
import com.sky.account.util.CurrencyFormatter;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;

public class BillListFragment extends Fragment {

    private FragmentBillListBinding binding;
    private AppDatabase db;
    private ExecutorService executor;
    private RecordAdapter adapter;
    private Calendar currentMonth = Calendar.getInstance();
    private final SimpleDateFormat monthFormat = new SimpleDateFormat("yyyy年MM月", Locale.getDefault());
    private boolean viewCreated = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentBillListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = ((AppApplication) requireActivity().getApplication()).getDatabase();
        executor = AppExecutors.newSingleThreadExecutor();
        viewCreated = true;

        if (savedInstanceState != null) {
            long savedMonth = savedInstanceState.getLong("currentMonth", -1);
            if (savedMonth >= 0) {
                currentMonth.setTimeInMillis(savedMonth);
            }
        }

        setupRecyclerView();
        setupMonthPicker();
        updateMonthDisplay();
        loadRecords();
    }

    @Override
    public void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putLong("currentMonth", currentMonth.getTimeInMillis());
    }

    private void setupRecyclerView() {
        adapter = new RecordAdapter();
        adapter.setOnRecordClickListener(new RecordAdapter.OnRecordClickListener() {
            @Override
            public void onRecordClick(Record record) {
                Bundle args = new Bundle();
                args.putLong("recordId", record.getId());
                Navigation.findNavController(requireView())
                        .navigate(R.id.action_bill_to_add, args);
            }

            @Override
            public void onRecordLongClick(Record record) {
                showDeleteDialog(record);
            }
        });

        binding.rvRecords.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecords.setAdapter(adapter);
    }

    private void setupMonthPicker() {
        binding.btnPrevMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, -1);
            updateMonthDisplay();
            loadRecords();
        });

        binding.btnNextMonth.setOnClickListener(v -> {
            currentMonth.add(Calendar.MONTH, 1);
            updateMonthDisplay();
            loadRecords();
        });
    }

    private void updateMonthDisplay() {
        binding.tvMonth.setText(monthFormat.format(currentMonth.getTime()));
    }

    private void loadRecords() {
        long startTime = getMonthStart(currentMonth);
        long endTime = getMonthEnd(currentMonth);

        executor.execute(() -> {
            RecordDao dao = db.recordDao();
            List<Record> records = dao.getByTimeRange(startTime, endTime);
            RecordDao.MonthlySummary summary = dao.getMonthlySummary(startTime, endTime);

            Activity activity = getActivity();
            if (activity != null) {
                activity.runOnUiThread(() -> {
                    if (binding == null || adapter == null || !isAdded()) return;
                    adapter.setRecords(records);

                    boolean isEmpty = records == null || records.isEmpty();
                    binding.layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
                    binding.rvRecords.setVisibility(isEmpty ? View.GONE : View.VISIBLE);

                    if (summary != null) {
                        binding.tvMonthExpense.setText(CurrencyFormatter.formatYuan(summary.expense));
                        binding.tvMonthIncome.setText(CurrencyFormatter.formatYuan(summary.income));
                    } else {
                        binding.tvMonthExpense.setText("¥0.00");
                        binding.tvMonthIncome.setText("¥0.00");
                    }
                });
            }
        });
    }

    private void showDeleteDialog(Record record) {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.delete_confirm_title)
                .setMessage(R.string.delete_confirm_message)
                .setPositiveButton(R.string.delete, (dialog, which) -> {
                    executor.execute(() -> {
                        db.recordDao().delete(record);
                        Activity activity = getActivity();
                        if (activity != null) {
                            activity.runOnUiThread(() -> {
                                if (binding == null || !isAdded()) return;
                                Toast.makeText(requireContext(), R.string.deleted, Toast.LENGTH_SHORT).show();
                                loadRecords();
                            });
                        }
                    });
                })
                .setNegativeButton(R.string.cancel, null)
                .show();
    }

    private long getMonthStart(Calendar cal) {
        Calendar start = (Calendar) cal.clone();
        start.set(Calendar.DAY_OF_MONTH, 1);
        start.set(Calendar.HOUR_OF_DAY, 0);
        start.set(Calendar.MINUTE, 0);
        start.set(Calendar.SECOND, 0);
        start.set(Calendar.MILLISECOND, 0);
        return start.getTimeInMillis();
    }

    private long getMonthEnd(Calendar cal) {
        Calendar end = (Calendar) cal.clone();
        end.set(Calendar.DAY_OF_MONTH, end.getActualMaximum(Calendar.DAY_OF_MONTH));
        end.set(Calendar.HOUR_OF_DAY, 23);
        end.set(Calendar.MINUTE, 59);
        end.set(Calendar.SECOND, 59);
        end.set(Calendar.MILLISECOND, 999);
        return end.getTimeInMillis();
    }

    @Override
    public void onResume() {
        super.onResume();
        if (viewCreated) {
            viewCreated = false;
        } else {
            loadRecords();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        executor.shutdown();
        binding = null;
    }
}
