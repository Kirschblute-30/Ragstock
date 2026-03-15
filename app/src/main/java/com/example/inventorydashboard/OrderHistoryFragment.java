package com.example.inventorydashboard;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.material.chip.Chip;
import com.google.android.material.chip.ChipGroup;

import java.util.ArrayList;
import java.util.List;

public class OrderHistoryFragment extends Fragment {

    private RecyclerView recyclerView;
    private OrderHistoryAdapter adapter;
    private ProductViewModel productViewModel;
    private TextView tvStockInCount, tvSalesCount, tvAdjustsCount;
    private List<Order> allOrders = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_order_history, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new OrderHistoryAdapter(getContext());
        recyclerView.setAdapter(adapter);

        tvStockInCount = view.findViewById(R.id.tv_stock_in_count);
        tvSalesCount = view.findViewById(R.id.tv_sales_count);
        tvAdjustsCount = view.findViewById(R.id.tv_adjusts_count);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);
        productViewModel.getAllOrders().observe(getViewLifecycleOwner(), orders -> {
            if (orders != null) {
                allOrders = orders;
                updateKpiCards(orders);
                // Refresh the list with the currently selected filter
                ChipGroup chipGroup = view.findViewById(R.id.chipGroup);
                Chip checkedChip = view.findViewById(chipGroup.getCheckedChipId());
                filterOrderHistory(checkedChip.getText().toString());
            }
        });

        ChipGroup chipGroup = view.findViewById(R.id.chipGroup);
        chipGroup.setOnCheckedChangeListener((group, checkedId) -> {
            Chip chip = group.findViewById(checkedId);
            if (chip != null) {
                filterOrderHistory(chip.getText().toString());
            }
        });

        return view;
    }

    private void updateKpiCards(List<Order> orders) {
        int stockInCount = 0;
        int salesCount = 0;
        int adjustsCount = 0;

        for (Order order : orders) {
            switch (order.getType()) {
                case "Stock In":
                    stockInCount++;
                    break;
                case "Sales":
                    salesCount++;
                    break;
                case "Adjust": // Corrected from "Adjusts"
                    adjustsCount++;
                    break;
            }
        }

        tvStockInCount.setText(String.valueOf(stockInCount));
        tvSalesCount.setText(String.valueOf(salesCount));
        tvAdjustsCount.setText(String.valueOf(adjustsCount));
    }

    private void filterOrderHistory(String filter) {
        List<Order> filteredList = new ArrayList<>();
        if ("All".equalsIgnoreCase(filter)) {
            filteredList.addAll(allOrders);
        } else {
            String typeToFilter = filter;
            if ("Adjustments".equalsIgnoreCase(filter)) {
                typeToFilter = "Adjust"; // Map chip text to order type
            }
            for (Order order : allOrders) {
                if (order.getType().equalsIgnoreCase(typeToFilter)) {
                    filteredList.add(order);
                }
            }
        }
        adapter.setOrders(filteredList);
    }
}