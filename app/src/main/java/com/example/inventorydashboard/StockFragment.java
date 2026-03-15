package com.example.inventorydashboard;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class StockFragment extends Fragment implements ProductAdapter.OnProductClickListener {

    private RecyclerView rvProducts;
    private ProductAdapter adapter;
    private ProductViewModel productViewModel;
    private List<Product> allProducts = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_stock, container, false);

        rvProducts = view.findViewById(R.id.rv_products);
        rvProducts.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new ProductAdapter(Collections.emptyList(), this);
        rvProducts.setAdapter(adapter);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            allProducts = products;
            filterProducts("All"); // Default to show all
        });

        ChipGroup chipGroup = view.findViewById(R.id.chip_group_filter);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                filterProducts(chip.getText().toString());
            }
        });

        MaterialButton addButton = view.findViewById(R.id.btn_add);
        addButton.setOnClickListener(v -> {
            getParentFragmentManager().beginTransaction()
                    .replace(R.id.fragment_container, new ReceiveFragment())
                    .addToBackStack(null)
                    .commit();
        });

        return view;
    }

    private void filterProducts(String category) {
        List<Product> filteredList = new ArrayList<>();
        if (category.equalsIgnoreCase("All")) {
            filteredList.addAll(allProducts);
        } else {
            for (Product product : allProducts) {
                if (product.getCategory().equalsIgnoreCase(category)) {
                    filteredList.add(product);
                }
            }
        }
        adapter.setProducts(filteredList);
    }

    @Override
    public void onProductClick(Product product) {
        View dialogView = LayoutInflater.from(getContext()).inflate(R.layout.dialog_adjust_stock, null);
        TextView tvProductName = dialogView.findViewById(R.id.tv_product_name);
        EditText etNewQuantity = dialogView.findViewById(R.id.et_new_quantity);
        EditText etNewPrice = dialogView.findViewById(R.id.et_new_price);
        EditText etAdjustNotes = dialogView.findViewById(R.id.et_adjust_notes);

        tvProductName.setText(product.getName());
        etNewQuantity.setText(String.valueOf(product.getStockCount()));
        etNewPrice.setText(String.valueOf(product.getPrice()));

        new MaterialAlertDialogBuilder(getContext())
                .setView(dialogView)
                .setPositiveButton("Confirm", (dialog, which) -> {
                    String newQuantityStr = etNewQuantity.getText().toString();
                    String newPriceStr = etNewPrice.getText().toString();
                    String notes = etAdjustNotes.getText().toString();

                    if (!TextUtils.isEmpty(newQuantityStr) && !TextUtils.isEmpty(newPriceStr)) {
                        int newQuantity = Integer.parseInt(newQuantityStr);
                        double newPrice = Double.parseDouble(newPriceStr);
                        productViewModel.adjustStock(product, newQuantity, newPrice, notes);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }
}