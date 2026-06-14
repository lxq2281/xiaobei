package com.sky.account.ui.add;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.GridLayoutManager;

import com.google.android.material.button.MaterialButtonToggleGroup;
import com.sky.account.AppApplication;
import com.sky.account.R;
import com.sky.account.data.dao.RecordDao;
import com.sky.account.data.db.AppDatabase;
import com.sky.account.data.model.Record;
import com.sky.account.databinding.FragmentAddRecordBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class AddRecordFragment extends Fragment {

    private FragmentAddRecordBinding binding;
    private AppDatabase db;
    private ExecutorService executor;
    private Calendar selectedTime = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault());

    private int currentType = 0; // 0=expense, 1=income
    private int selectedCategoryId = -1;
    private long editRecordId = -1;
    private boolean isEditMode = false;

    // 支出分类
    private static final CategoryAdapter.Category[] EXPENSE_CATEGORIES = {
            new CategoryAdapter.Category(0, "餐饮", R.drawable.food, 0),
            new CategoryAdapter.Category(1, "交通", R.drawable.traffic, 0),
            new CategoryAdapter.Category(2, "购物", R.drawable.shopping, 0),
            new CategoryAdapter.Category(4, "日用品", R.drawable.daily_necessities, 0),
            new CategoryAdapter.Category(5, "娱乐", R.drawable.joy, 0),
            new CategoryAdapter.Category(6, "居住", R.drawable.rent, 0),
            new CategoryAdapter.Category(7, "通讯", R.drawable.phone_bill, 0),
            new CategoryAdapter.Category(8, "医疗", R.drawable.medical_fee, 0),
            new CategoryAdapter.Category(9, "教育", R.drawable.education, 0),
            new CategoryAdapter.Category(10, "礼金", R.drawable.social_obligations, 0),
    };

    // 收入分类
    private static final CategoryAdapter.Category[] INCOME_CATEGORIES = {
            new CategoryAdapter.Category(0, "工资", R.drawable.ic_account_balance_wallet, 1),
            new CategoryAdapter.Category(1, "奖金", R.drawable.ic_card_giftcard, 1),
            new CategoryAdapter.Category(2, "兼职", R.drawable.ic_work, 1),
            new CategoryAdapter.Category(3, "理财", R.drawable.ic_trending_up, 1),
            new CategoryAdapter.Category(4, "其他收入", R.drawable.ic_more_horiz, 1),
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAddRecordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        db = ((AppApplication) requireActivity().getApplication()).getDatabase();
        executor = Executors.newSingleThreadExecutor();

        editRecordId = getArguments() != null ? getArguments().getLong("recordId", -1) : -1;
        isEditMode = editRecordId > 0;

        // 读取从首页快捷分类传入的 categoryId
        long quickCategoryId = getArguments() != null ? getArguments().getLong("categoryId", -1) : -1;

        setupTypeToggle();
        setupAmountInput();
        setupTimePicker();
        setupCategoryGrid();
        setupBackButton();
        setupSaveButton();

        if (isEditMode) {
            binding.tvTitle.setText(R.string.edit_record);
            loadRecord(editRecordId);
        } else {
            updateTimeDisplay();
            if (quickCategoryId >= 0) {
                selectedCategoryId = (int) quickCategoryId;
                CategoryAdapter adapter = (CategoryAdapter) binding.rvCategories.getAdapter();
                if (adapter != null) adapter.setSelectedId(selectedCategoryId);
            } else {
                selectDefaultCategory();
            }
        }
    }

    private void setupTypeToggle() {
        binding.toggleType.addOnButtonCheckedListener((group, checkedId, isChecked) -> {
            if (!isChecked) return;
            currentType = (checkedId == R.id.btn_income) ? 1 : 0;
            setupCategoryGrid();
            selectDefaultCategory();
        });
    }

    private void setupAmountInput() {
        binding.etAmount.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}

            @Override
            public void afterTextChanged(Editable s) {
                String text = s.toString();
                if (text.contains(".")) {
                    int dotIndex = text.indexOf(".");
                    if (text.length() - dotIndex > 3) {
                        s.delete(dotIndex + 3, s.length());
                    }
                }
            }
        });
    }

    private void setupTimePicker() {
        binding.tvTime.setOnClickListener(v -> showDateTimePicker());
        updateTimeDisplay();
    }

    private void showDateTimePicker() {
        new DatePickerDialog(requireContext(), (view, year, month, day) -> {
            selectedTime.set(Calendar.YEAR, year);
            selectedTime.set(Calendar.MONTH, month);
            selectedTime.set(Calendar.DAY_OF_MONTH, day);

            new TimePickerDialog(requireContext(), (view2, hour, minute) -> {
                selectedTime.set(Calendar.HOUR_OF_DAY, hour);
                selectedTime.set(Calendar.MINUTE, minute);
                updateTimeDisplay();
            }, selectedTime.get(Calendar.HOUR_OF_DAY), selectedTime.get(Calendar.MINUTE), true).show();
        }, selectedTime.get(Calendar.YEAR), selectedTime.get(Calendar.MONTH),
                selectedTime.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateTimeDisplay() {
        binding.tvTime.setText(dateFormat.format(selectedTime.getTime()));
    }

    private void setupCategoryGrid() {
        CategoryAdapter.Category[] categories = (currentType == 0) ? EXPENSE_CATEGORIES : INCOME_CATEGORIES;
        List<CategoryAdapter.Category> list = new ArrayList<>();
        for (CategoryAdapter.Category c : categories) list.add(c);

        CategoryAdapter adapter = new CategoryAdapter(list);
        adapter.setOnCategoryClickListener(category -> selectedCategoryId = category.id);

        binding.rvCategories.setLayoutManager(new GridLayoutManager(requireContext(), 5));
        binding.rvCategories.setAdapter(adapter);

        if (selectedCategoryId >= 0) {
            adapter.setSelectedId(selectedCategoryId);
        }
    }

    private void selectDefaultCategory() {
        selectedCategoryId = 0;
        CategoryAdapter adapter = (CategoryAdapter) binding.rvCategories.getAdapter();
        if (adapter != null) adapter.setSelectedId(0);
    }

    private void setupBackButton() {
        binding.btnBack.setOnClickListener(v ->
                Navigation.findNavController(v).popBackStack());
    }

    private void setupSaveButton() {
        binding.btnSave.setOnClickListener(v -> saveRecord());
    }

    private void saveRecord() {
        String amountStr = binding.etAmount.getText().toString().trim();
        if (amountStr.isEmpty()) {
            Toast.makeText(requireContext(), R.string.amount_empty, Toast.LENGTH_SHORT).show();
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
            if (amount <= 0) throw new NumberFormatException();
        } catch (NumberFormatException e) {
            Toast.makeText(requireContext(), R.string.amount_invalid, Toast.LENGTH_SHORT).show();
            return;
        }

        // 查找分类信息
        CategoryAdapter.Category[] categories = (currentType == 0) ? EXPENSE_CATEGORIES : INCOME_CATEGORIES;
        String categoryName = "";
        int categoryIcon = 0;
        for (CategoryAdapter.Category c : categories) {
            if (c.id == selectedCategoryId) {
                categoryName = c.name;
                categoryIcon = c.iconRes;
                break;
            }
        }

        String note = binding.etNote.getText().toString().trim();
        long time = selectedTime.getTimeInMillis();

        Record record = new Record(currentType, amount, selectedCategoryId, categoryName, categoryIcon, note, time);

        executor.execute(() -> {
            RecordDao dao = db.recordDao();
            if (isEditMode) {
                record.setId(editRecordId);
                dao.update(record);
            } else {
                dao.insert(record);
            }
            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    Toast.makeText(requireContext(), R.string.save_success, Toast.LENGTH_SHORT).show();
                    Navigation.findNavController(requireView()).popBackStack();
                });
            }
        });
    }

    private void loadRecord(long recordId) {
        executor.execute(() -> {
            Record record = db.recordDao().getById(recordId);
            if (record != null && getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    currentType = record.getType();
                    selectedCategoryId = record.getCategoryId();
                    selectedTime.setTimeInMillis(record.getTime());

                    // 切换类型按钮
                    if (currentType == 1) {
                        binding.btnIncome.setChecked(true);
                    } else {
                        binding.btnExpense.setChecked(true);
                    }

                    binding.etAmount.setText(String.valueOf(record.getAmount()));
                    binding.etNote.setText(record.getNote());
                    updateTimeDisplay();
                    setupCategoryGrid();

                    CategoryAdapter adapter = (CategoryAdapter) binding.rvCategories.getAdapter();
                    if (adapter != null) adapter.setSelectedId(selectedCategoryId);
                });
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
