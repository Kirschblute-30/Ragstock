package com.example.inventorydashboard;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class OrderHistoryAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    private static final int TYPE_SECTION = 0;
    private static final int TYPE_ORDER_WITH_PRICE = 1;
    private static final int TYPE_ORDER_NO_PRICE = 2;

    private List<Object> items = new ArrayList<>();
    private final Context context;

    public OrderHistoryAdapter(Context context) {
        this.context = context;
    }

    @Override
    public int getItemViewType(int position) {
        if (items.get(position) instanceof String) {
            return TYPE_SECTION;
        } else {
            Order order = (Order) items.get(position);
            if ("Sales".equals(order.getType())) {
                return TYPE_ORDER_WITH_PRICE;
            } else {
                return TYPE_ORDER_NO_PRICE;
            }
        }
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        switch (viewType) {
            case TYPE_SECTION:
                return new SectionViewHolder(inflater.inflate(R.layout.item_section, parent, false));
            case TYPE_ORDER_WITH_PRICE:
                return new OrderWithPriceViewHolder(inflater.inflate(R.layout.item_order_with_price, parent, false));
            case TYPE_ORDER_NO_PRICE:
            default:
                return new OrderNoPriceViewHolder(inflater.inflate(R.layout.item_order_no_price, parent, false));
        }
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        int viewType = getItemViewType(position);
        if (viewType == TYPE_SECTION) {
            ((SectionViewHolder) holder).bind((String) items.get(position));
        } else {
            Order order = (Order) items.get(position);
            if (viewType == TYPE_ORDER_WITH_PRICE) {
                ((OrderWithPriceViewHolder) holder).bind(order);
            } else {
                ((OrderNoPriceViewHolder) holder).bind(order);
            }
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public void setOrders(List<Order> orders) {
        Map<String, List<Order>> groupedOrders = groupOrdersByDate(orders);
        items.clear();
        for (Map.Entry<String, List<Order>> entry : groupedOrders.entrySet()) {
            items.add(entry.getKey());
            items.addAll(entry.getValue());
        }
        notifyDataSetChanged();
    }

    private Map<String, List<Order>> groupOrdersByDate(List<Order> orders) {
        Map<String, List<Order>> groupedMap = new LinkedHashMap<>();
        SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
        Calendar today = Calendar.getInstance();
        Calendar yesterday = Calendar.getInstance();
        yesterday.add(Calendar.DAY_OF_YEAR, -1);

        for (Order order : orders) {
            Calendar orderDate = Calendar.getInstance();
            orderDate.setTimeInMillis(order.getTimestamp());
            String dateString;
            if (isSameDay(orderDate, today)) {
                dateString = "Today";
            } else if (isSameDay(orderDate, yesterday)) {
                dateString = "Yesterday";
            } else {
                dateString = sdf.format(orderDate.getTime());
            }

            if (!groupedMap.containsKey(dateString)) {
                groupedMap.put(dateString, new ArrayList<>());
            }
            groupedMap.get(dateString).add(order);
        }
        return groupedMap;
    }

    private boolean isSameDay(Calendar cal1, Calendar cal2) {
        return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
                cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR);
    }

    static class SectionViewHolder extends RecyclerView.ViewHolder {
        TextView tvSectionTitle;

        public SectionViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSectionTitle = itemView.findViewById(R.id.tv_section_title);
        }

        void bind(String title) {
            tvSectionTitle.setText(title);
        }
    }

    class OrderWithPriceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivOrderTypeIcon;
        TextView tvOrderName, tvOrderDetails, tvOrderPrice, tvOrderQuantity;
        View cardOrderRow;

        public OrderWithPriceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivOrderTypeIcon = itemView.findViewById(R.id.iv_order_type_icon);
            tvOrderName = itemView.findViewById(R.id.tv_order_name);
            tvOrderDetails = itemView.findViewById(R.id.tv_order_details);
            tvOrderPrice = itemView.findViewById(R.id.tv_order_price);
            tvOrderQuantity = itemView.findViewById(R.id.tv_order_quantity);
            cardOrderRow = itemView.findViewById(R.id.card_order_row);
        }

        void bind(Order order) {
            tvOrderName.setText(order.getProductName());
            tvOrderPrice.setText("+₱" + String.format(Locale.US, "%,.0f", order.getPrice()));
            tvOrderPrice.setTextColor(ContextCompat.getColor(context, R.color.success));
            tvOrderQuantity.setText(String.valueOf(order.getQuantity()));
            tvOrderQuantity.setTextColor(ContextCompat.getColor(context, R.color.warning)); // Changed to red
            ivOrderTypeIcon.setImageResource(R.drawable.ic_arrow_upward);
            ivOrderTypeIcon.setColorFilter(ContextCompat.getColor(context, R.color.primary));
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault());
            String details = sdf.format(new Date(order.getTimestamp())) + " • Sold to " + order.getSupplier();
            tvOrderDetails.setText(details);

            cardOrderRow.setOnClickListener(v -> OrderDetailsDialog.show(context, order));
        }
    }

    class OrderNoPriceViewHolder extends RecyclerView.ViewHolder {
        ImageView ivOrderTypeIcon;
        TextView tvOrderName, tvOrderDetails, tvOrderQuantity;
        View cardOrderRow;

        public OrderNoPriceViewHolder(@NonNull View itemView) {
            super(itemView);
            ivOrderTypeIcon = itemView.findViewById(R.id.iv_order_type_icon);
            tvOrderName = itemView.findViewById(R.id.tv_order_name);
            tvOrderDetails = itemView.findViewById(R.id.tv_order_details);
            tvOrderQuantity = itemView.findViewById(R.id.tv_order_quantity);
            cardOrderRow = itemView.findViewById(R.id.card_order_row);
        }

        void bind(Order order) {
            tvOrderName.setText(order.getProductName());
            int quantity = order.getQuantity();
            SimpleDateFormat sdf = new SimpleDateFormat("MMM d, hh:mm a", Locale.getDefault());
            String detailsPrefix = sdf.format(new Date(order.getTimestamp()));

            if (quantity >= 0) {
                tvOrderQuantity.setText("+" + quantity);
                tvOrderQuantity.setTextColor(ContextCompat.getColor(context, R.color.success));
            } else {
                tvOrderQuantity.setText(String.valueOf(quantity));
                tvOrderQuantity.setTextColor(ContextCompat.getColor(context, R.color.warning));
            }

            if ("Stock In".equals(order.getType())) {
                ivOrderTypeIcon.setImageResource(R.drawable.ic_arrow_downward);
                ivOrderTypeIcon.setColorFilter(ContextCompat.getColor(context, R.color.success));
                tvOrderDetails.setText(detailsPrefix + " • Received from " + order.getSupplier());
            } else { // Adjust
                ivOrderTypeIcon.setImageResource(R.drawable.ic_exclamation);
                ivOrderTypeIcon.setColorFilter(ContextCompat.getColor(context, R.color.warning));
                tvOrderDetails.setText(detailsPrefix + " • " + order.getNotes());
            }

            cardOrderRow.setOnClickListener(v -> OrderDetailsDialog.show(context, order));
        }
    }
}