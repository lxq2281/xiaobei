package com.sky.account.data.db;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import com.sky.account.data.dao.RecordDao;
import com.sky.account.data.model.Record;

@Database(entities = {Record.class}, version = 3, exportSchema = true)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase INSTANCE;

    public abstract RecordDao recordDao();

    /** v1→v2: amount 从 double (REAL) 迁移为 long (INTEGER, 单位：分) */
    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE TABLE records_new ("
                    + "id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,"
                    + "type INTEGER NOT NULL,"
                    + "amount INTEGER NOT NULL,"
                    + "categoryId INTEGER NOT NULL,"
                    + "categoryName TEXT,"
                    + "categoryIcon INTEGER NOT NULL,"
                    + "note TEXT,"
                    + "time INTEGER NOT NULL)");
            db.execSQL("INSERT INTO records_new (id, type, amount, categoryId, categoryName, categoryIcon, note, time) "
                    + "SELECT id, type, ROUND(amount * 100), categoryId, categoryName, categoryIcon, note, time FROM records");
            db.execSQL("DROP TABLE records");
            db.execSQL("ALTER TABLE records_new RENAME TO records");
        }
    };

    /** v2→v3: 为 time 列添加索引，提升按时间范围查询的性能 */
    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(@NonNull SupportSQLiteDatabase db) {
            db.execSQL("CREATE INDEX IF NOT EXISTS `index_records_time` ON `records` (`time`)");
        }
    };

    public static AppDatabase getInstance(Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "account.db"
                    ).addMigrations(MIGRATION_1_2, MIGRATION_2_3)
                     .build();
                }
            }
        }
        return INSTANCE;
    }
}
