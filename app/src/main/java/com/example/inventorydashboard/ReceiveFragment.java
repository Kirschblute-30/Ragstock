package com.example.inventorydashboard;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;

import java.util.ArrayList;
import java.util.List;

public class ReceiveFragment extends Fragment {

    private ProductViewModel productViewModel;
    private AutoCompleteTextView productDropdown;
    private AutoCompleteTextView supplierDropdown;
    private TextInputEditText etQuantity;
    private TextInputEditText etNotes;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_receive, container, false);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);

        productDropdown = view.findViewById(R.id.actv_product);
        supplierDropdown = view.findViewById(R.id.actv_supplier);
        etQuantity = view.findViewById(R.id.et_quantity);
        etNotes = view.findViewById(R.id.et_notes);

        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null && getContext() != null) {
                List<String> productNames = new ArrayList<>();
                for (Product product : products) {
                    productNames.add(product.getName());
                }
                ArrayAdapter<String> productAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, productNames);
                productDropdown.setAdapter(productAdapter);
            }
        });

        productViewModel.getStockUpdateResult().observe(getViewLifecycleOwner(), event -> {
            Boolean success = event.getContentIfNotHandled();
            if (success != null && getContext() != null) {
                if (success) {
                    Toast.makeText(getContext(), "Stock received!", Toast.LENGTH_SHORT).show();
                    // Clear fields
                    productDropdown.setText("", false);
                    etQuantity.setText("");
                    supplierDropdown.setText("", false);
                    etNotes.setText("");
                } else {
                    Toast.makeText(getContext(), "Product not found!", Toast.LENGTH_SHORT).show();
                }
            }
        });

        // Dummy data for suppliers
        List<String> suppliers = getSuppliers();
        if (getContext() != null) {
            ArrayAdapter<String> supplierAdapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, suppliers);
            supplierDropdown.setAdapter(supplierAdapter);
        }

        MaterialButton confirmButton = view.findViewById(R.id.btn_confirm);
        confirmButton.setOnClickListener(v -> {
            receiveStock();
        });

        ImageView backButton = view.findViewById(R.id.btn_back);
        backButton.setOnClickListener(v -> {
            getParentFragmentManager().popBackStack();
        });

        return view;
    }

    private void receiveStock() {
        String productName = productDropdown.getText().toString();
        String quantityStr = etQuantity.getText().toString();
        String supplier = supplierDropdown.getText().toString();
        String notes = etNotes.getText().toString();

        if (TextUtils.isEmpty(productName) || TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(getContext(), "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        int quantity = Integer.parseInt(quantityStr);

        productViewModel.receiveStock(productName, quantity, supplier, notes);
    }

    private List<String> getSuppliers() {
        List<String> suppliers = new ArrayList<>();
        suppliers.add("Supplier A");
        suppliers.add("Supplier B");
        suppliers.add("Supplier C");
        return suppliers;
    }
}