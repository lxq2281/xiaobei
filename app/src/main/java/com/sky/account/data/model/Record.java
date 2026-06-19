package com.sky.account.data.model;

import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(tableName = "records", indices = {@Index("time")})
public class Record {

    @PrimaryKey(autoGenerate = true)
    private long id;
    private int type;           // 0=支出, 1=收入
    private long amount;        // 金额，单位：分
    private int categoryId;
    private String categoryName;
    private int categoryIcon;
    private String note;
    private long time;          // 时间戳

    public Record() {
    }

    @Ignore
    public Record(int type, long amount, int categoryId, String categoryName, int categoryIcon, String note, long time) {
        this.type = type;
        this.amount = amount;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.categoryIcon = categoryIcon;
        this.note = note;
        this.time = time;
    }

    // Getters & Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public int getType() { return type; }
    public void setType(int type) {
        if (type != 0 && type != 1) {
            throw new IllegalArgumentException("type must be 0 (expense) or 1 (income), got: " + type);
        }
        this.type = type;
    }

    public long getAmount() { return amount; }
    public void setAmount(long amount) { this.amount = amount; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public String getCategoryName() { return categoryName; }
    public void setCategoryName(String categoryName) { this.categoryName = categoryName; }

    public int getCategoryIcon() { return categoryIcon; }
    public void setCategoryIcon(int categoryIcon) { this.categoryIcon = categoryIcon; }

    public String getNote() { return note; }
    public void setNote(String note) { this.note = note; }

    public long getTime() { return time; }
    public void setTime(long time) { this.time = time; }
}
