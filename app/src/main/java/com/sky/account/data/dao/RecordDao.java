package com.sky.account.data.dao;

import androidx.annotation.Nullable;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.sky.account.data.model.Record;

import java.util.List;

@Dao
public interface RecordDao {

    @Insert
    long insert(Record record);

    @Update
    void update(Record record);

    @Delete
    void delete(Record record);

    @Nullable
    @Query("SELECT * FROM records WHERE id = :id")
    Record getById(long id);

    @Query("SELECT * FROM records WHERE time >= :startTime AND time < :endTime ORDER BY time DESC")
    List<Record> getByTimeRange(long startTime, long endTime);

    @Nullable
    @Query("SELECT SUM(CASE WHEN type = 0 THEN amount ELSE 0 END) AS expense, " +
           "SUM(CASE WHEN type = 1 THEN amount ELSE 0 END) AS income, " +
           "COUNT(*) AS count " +
           "FROM records WHERE time >= :startTime AND time < :endTime")
    MonthlySummary getMonthlySummary(long startTime, long endTime);

    /** 月度分类汇总（用于饼图） */
    @Query("SELECT categoryId, categoryName, categoryIcon, type, SUM(amount) AS total " +
           "FROM records WHERE time >= :startTime AND time < :endTime " +
           "GROUP BY categoryId, categoryName, categoryIcon, type ORDER BY total DESC")
    List<CategorySummary> getCategorySummary(long startTime, long endTime);

    /** 年度汇总 */
    @Nullable
    @Query("SELECT SUM(CASE WHEN type = 0 THEN amount ELSE 0 END) AS expense, " +
           "SUM(CASE WHEN type = 1 THEN amount ELSE 0 END) AS income, " +
           "COUNT(*) AS count " +
           "FROM records WHERE time >= :startTime AND time < :endTime")
    MonthlySummary getYearlySummary(long startTime, long endTime);

    /** 年度每天的平均支出天数（有记录的天数）— UTC 版，保留兼容 */
    @Query("SELECT COUNT(DISTINCT CAST(time / 86400000 AS INTEGER)) " +
           "FROM records WHERE type = 0 AND time >= :startTime AND time < :endTime")
    int getExpenseDays(long startTime, long endTime);

    /** 获取指定时间范围内所有支出记录的时间戳（用于本地时区天数统计） */
    @Query("SELECT time FROM records WHERE type = 0 AND time >= :startTime AND time < :endTime")
    List<Long> getExpenseTimestamps(long startTime, long endTime);

    class MonthlySummary {
        public long expense;
        public long income;
        public int count;
    }

    class CategorySummary {
        public int categoryId;
        public String categoryName;
        public int categoryIcon;
        public int type;
        public long total;
    }
}
