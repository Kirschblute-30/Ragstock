package com.example.inventorydashboard;

import android.app.Application;
import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import java.util.List;

public class ProductViewModel extends AndroidViewModel {

    private ProductRepository repository;
    private LiveData<List<Product>> allProducts;
    private LiveData<List<Order>> allOrders;
    private MutableLiveData<Event<Boolean>> stockUpdateResult = new MutableLiveData<>();
    private MutableLiveData<Event<String>> salesResult = new MutableLiveData<>();

    public ProductViewModel(@NonNull Application application) {
        super(application);
        repository = new ProductRepository(application);
        allProducts = repository.getAllProducts();
        allOrders = repository.getAllOrders();
    }

    public LiveData<List<Product>> getAllProducts() {
        return allProducts;
    }

    public LiveData<List<Order>> getAllOrders() {
        return allOrders;
    }

    public LiveData<Event<Boolean>> getStockUpdateResult() {
        return stockUpdateResult;
    }

    public LiveData<Event<String>> getSalesResult() {
        return salesResult;
    }

    public void insert(Product product) {
        repository.insert(product);
    }

    public void insert(Order order) {
        repository.insert(order);
    }

    public void update(Product product) {
        repository.update(product);
    }

    public void receiveStock(String productName, int quantity, String supplier, String notes) {
        repository.getProductByName(productName, product -> {
            if (product != null) {
                double transactionValue = product.getPrice() * quantity;
                product.setStockCount(product.getStockCount() + quantity);
                repository.update(product);
                Order order = new Order(productName, quantity, transactionValue, "Stock In", System.currentTimeMillis(), supplier, notes);
                insert(order);
                stockUpdateResult.postValue(new Event<>(true));
            } else {
                stockUpdateResult.postValue(new Event<>(false));
            }
        });
    }

    public void adjustStock(Product product, int newQuantity, double newPrice, String notes) {
        int quantityChanged = newQuantity - product.getStockCount();
        double transactionValue = newPrice * quantityChanged;
        product.setStockCount(newQuantity);
        product.setPrice(newPrice);
        repository.update(product);

        Order order = new Order(product.getName(), quantityChanged, transactionValue, "Adjust", System.currentTimeMillis(), "", notes);
        insert(order);
    }

    public void recordSale(String productName, int quantity, String customer, String notes) {
        repository.getProductByName(productName, product -> {
            if (product == null) {
                salesResult.postValue(new Event<>("Product not found."));
                return;
            }
            if (product.getStockCount() < quantity) {
                salesResult.postValue(new Event<>("Insufficient stock."));
                return;
            }

            double totalPrice = product.getPrice() * quantity;
            product.setStockCount(product.getStockCount() - quantity);
            repository.update(product);

            Order order = new Order(productName, -quantity, totalPrice, "Sales", System.currentTimeMillis(), customer, notes);
            insert(order);
            salesResult.postValue(new Event<>("Sale recorded successfully!"));
        });
    }
}