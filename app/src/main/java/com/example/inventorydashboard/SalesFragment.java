package com.example.inventorydashboard;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.EditText;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.List;

public class SalesFragment extends Fragment {

    private ProductViewModel productViewModel;
    private AutoCompleteTextView productDropdown;
    private EditText etQuantity, etTotalPrice, etCustomer, etNotes;
    private Product selectedProduct;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_sales, container, false);

        productViewModel = new ViewModelProvider(requireActivity()).get(ProductViewModel.class);

        productDropdown = view.findViewById(R.id.actv_product);
        etQuantity = view.findViewById(R.id.et_quantity);
        etTotalPrice = view.findViewById(R.id.et_total_price);
        etCustomer = view.findViewById(R.id.et_customer);
        etNotes = view.findViewById(R.id.et_notes);

        productViewModel.getAllProducts().observe(getViewLifecycleOwner(), products -> {
            if (products != null && getContext() != null) {
                List<String> productNames = new ArrayList<>();
                for (Product p : products) {
                    productNames.add(p.getName());
                }
                ArrayAdapter<String> adapter = new ArrayAdapter<>(getContext(), android.R.layout.simple_dropdown_item_1line, productNames);
                productDropdown.setAdapter(adapter);

                productDropdown.setOnItemClickListener((parent, view1, position, id) -> {
                    String selectedName = (String) parent.getItemAtPosition(position);
                    for (Product p : products) {
                        if (p.getName().equals(selectedName)) {
                            selectedProduct = p;
                            updatePrice();
                            break;
                        }
                    }
                });
            }
        });

        etQuantity.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                updatePrice();
            }
            @Override
            public void afterTextChanged(Editable s) {}
        });

        productViewModel.getSalesResult().observe(getViewLifecycleOwner(), event -> {
            String message = event.getContentIfNotHandled();
            if (message != null && getContext() != null) {
                Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
                if (message.equals("Sale recorded successfully!")) {
                    clearForm();
                }
            }
        });

        MaterialButton confirmSaleButton = view.findViewById(R.id.btn_confirm_sale);
        confirmSaleButton.setOnClickListener(v -> recordSale());

        return view;
    }

    private void updatePrice() {
        if (selectedProduct != null && !TextUtils.isEmpty(etQuantity.getText())) {
            try {
                int quantity = Integer.parseInt(etQuantity.getText().toString());
                double totalPrice = selectedProduct.getPrice() * quantity;
                etTotalPrice.setText(String.format("%.2f", totalPrice));
            } catch (NumberFormatException e) {
                etTotalPrice.setText("");
            }
        } else {
            etTotalPrice.setText("");
        }
    }

    private void recordSale() {
        String productName = productDropdown.getText().toString();
        String quantityStr = etQuantity.getText().toString();
        String customer = etCustomer.getText().toString();
        String notes = etNotes.getText().toString();

        if (TextUtils.isEmpty(productName) || TextUtils.isEmpty(quantityStr)) {
            Toast.makeText(getContext(), "Please select a product and enter a quantity.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            int quantity = Integer.parseInt(quantityStr);
            productViewModel.recordSale(productName, quantity, customer, notes);
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid quantity.", Toast.LENGTH_SHORT).show();
        }
    }

    private void clearForm() {
        productDropdown.setText("", false);
        etQuantity.setText("");
        etTotalPrice.setText("");
        etCustomer.setText("");
        etNotes.setText("");
        selectedProduct = null;
    }
}