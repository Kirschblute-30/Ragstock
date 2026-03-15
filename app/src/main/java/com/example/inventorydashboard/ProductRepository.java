package com.example.inventorydashboard;

import android.app.Application;
import androidx.lifecycle.LiveData;
import java.util.List;
import java.util.function.Consumer;

public class ProductRepository {

    private ProductDao productDao;
    private OrderDao orderDao;
    private LiveData<List<Product>> allProducts;
    private LiveData<List<Order>> allOrders;

    public ProductRepository(Application application) {
        AppDatabase db = AppDatabase.getDatabase(application);
        productDao = db.productDao();
        orderDao = db.orderDao();
        allProducts = productDao.getAllProducts();
        allOrders = orderDao.getAllOrders();
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<Order>> getAllOrders() {
        return allOrders;
    }

    public void insert(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.insert(product);
        });
    }

    public void insert(Order order) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            orderDao.insert(order);
        });
    }

    public void update(Product product) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            productDao.update(product);
        });
    }

    public void getProductByName(String name, Consumer<Product> callback) {
        AppDatabase.databaseWriteExecutor.execute(() -> {
            Product product = productDao.getProductByName(name);
            callback.accept(product);
        });
    }
}