package com.sky.account.ui.add;

class AddRecordFormState {

    private int currentType = 0;
    private int selectedCategoryId = -1;

    int getCurrentType() {
        return currentType;
    }

    int getSelectedCategoryId() {
        return selectedCategoryId;
    }

    void selectCategory(int categoryId) {
        selectedCategoryId = categoryId;
    }

    void selectDefaultCategory() {
        selectedCategoryId = 0;
    }

    void onUserTypeSelected(int type) {
        currentType = type;
        selectDefaultCategory();
    }

    void loadExistingRecord(int type, int categoryId) {
        currentType = type;
        selectedCategoryId = categoryId;
    }
}
