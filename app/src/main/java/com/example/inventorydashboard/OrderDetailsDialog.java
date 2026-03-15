package com.example.inventorydashboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.TextView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class OrderDetailsDialog {

    public static void show(Context context, Order order) {
        View dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_order_details, null);

        TextView tvDialogProductName = dialogView.findViewById(R.id.tv_dialog_product_name);
        TextView tvDialogDateTime = dialogView.findViewById(R.id.tv_dialog_datetime);
        TextView tvDialogSupplierLabel = dialogView.findViewById(R.id.tv_dialog_supplier_label);
        TextView tvDialogSupplier = dialogView.findViewById(R.id.tv_dialog_supplier);
        TextView tvDialogNotes = dialogView.findViewById(R.id.tv_dialog_notes);

        tvDialogProductName.setText("Product: " + order.getProductName());
        SimpleDateFormat sdf = new SimpleDateFormat("MM/dd/yyyy, hh:mm a", Locale.getDefault());
        String dateTimeString = sdf.format(new Date(order.getTimestamp()));
        tvDialogDateTime.setText("Date: " + dateTimeString);
        
        if ("Sales".equals(order.getType())) {
            tvDialogSupplierLabel.setText("Buyer");
        } else {
            tvDialogSupplierLabel.setText("Supplier");
        }

        tvDialogSupplier.setText(order.getSupplier() != null && !order.getSupplier().isEmpty() ? order.getSupplier() : "N/A");
        tvDialogNotes.setText(order.getNotes() != null && !order.getNotes().isEmpty() ? order.getNotes() : "No notes for this entry.");

        new MaterialAlertDialogBuilder(context)
                .setView(dialogView)
                .setPositiveButton("OK", null)
                .show();
    }
}
