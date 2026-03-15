package com.example.inventorydashboard;

import android.content.Context;
import androidx.annotation.NonNull;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.migration.Migration;
import androidx.sqlite.db.SupportSQLiteDatabase;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Database(entities = {Product.class, Order.class}, version = 4)
public abstract class AppDatabase extends RoomDatabase {
    public abstract ProductDao productDao();
    public abstract OrderDao orderDao();

    private static volatile AppDatabase INSTANCE;

    private static final int NUMBER_OF_THREADS = 4;
    static final ExecutorService databaseWriteExecutor = Executors.newFixedThreadPool(NUMBER_OF_THREADS);

    static final Migration MIGRATION_1_2 = new Migration(1, 2) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("CREATE TABLE IF NOT EXISTS `orders` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `productName` TEXT, `quantity` INTEGER NOT NULL, `type` TEXT, `timestamp` INTEGER NOT NULL)");
        }
    };

    static final Migration MIGRATION_2_3 = new Migration(2, 3) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE `orders` ADD COLUMN `supplier` TEXT");
            database.execSQL("ALTER TABLE `orders` ADD COLUMN `notes` TEXT");
        }
    };

    static final Migration MIGRATION_3_4 = new Migration(3, 4) {
        @Override
        public void migrate(SupportSQLiteDatabase database) {
            database.execSQL("ALTER TABLE `orders` ADD COLUMN `price` REAL NOT NULL DEFAULT 0.0");
        }
    };

    public static AppDatabase getDatabase(final Context context) {
        if (INSTANCE == null) {
            synchronized (AppDatabase.class) {
                if (INSTANCE == null) {
                    INSTANCE = Room.databaseBuilder(context.getApplicationContext(),
                            AppDatabase.class, "inventory_database")
                            .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                            .addCallback(new Callback() {
                                @Override
                                public void onCreate(@NonNull SupportSQLiteDatabase db) {
                                    super.onCreate(db);
                                    databaseWriteExecutor.execute(() -> {
                                        // Get DAO from the created instance
                                        ProductDao dao = INSTANCE.productDao();

                                        // Add initial products
                                        dao.insert(new Product("White Round Rags (Special)", "white round", "kg", 55, 150, 20));
                                        dao.insert(new Product("Colored Round Rags (Assorted)", "colored round", "kg", 25, 45, 60));
                                        dao.insert(new Product("Premium White ½kg Pack", "premium", "pcs", 35, 200, 50));
                                        dao.insert(new Product("Recycled Grade (Per Piece)", "recycled", "pcs", 5, 500, 100));
                                        dao.insert(new Product("Small Cut Scraps", "small cut", "pcs", 18, 12, 20));
                                    });
                                }
                            })
                            .build();
                }
            }
        }
        return INSTANCE;
    }
}