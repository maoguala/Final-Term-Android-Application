package com.example.yonho_soybean_menu;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.chip.ChipGroup;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class StaffHomeActivity extends AppCompatActivity {

    private DataBaseHelper dbHelper;
    private TextView tvTotalAmount;
    private RecyclerView rvOrders;
    private OrderAdapter orderAdapter;
    private int currentDays = 3;
    private int currentTotalAmount = 0;
    private List<DataBaseHelper.OrderRecord> currentFilteredOrders = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_staff_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        dbHelper = new DataBaseHelper(this);
        dbHelper.renameOrderItem("原味", "原味蛋餅", 30);
        tvTotalAmount = findViewById(R.id.tv_staff_total_amount);
        rvOrders = findViewById(R.id.rv_staff_orders);
        ChipGroup chipGroup = findViewById(R.id.chip_group_range);
        Button btnLogout = findViewById(R.id.btn_staff_logout);
        Button btnCorrespondingDay = findViewById(R.id.btn_corresponding_day);

        rvOrders.setLayoutManager(new LinearLayoutManager(this));
        rvOrders.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        orderAdapter = new OrderAdapter(new ArrayList<>(), this::showOrderDetailDialog);
        rvOrders.setAdapter(orderAdapter);

        chipGroup.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.contains(R.id.chip_7_days)) {
                currentDays = 7;
            } else if (checkedIds.contains(R.id.chip_30_days)) {
                currentDays = 30;
            } else {
                currentDays = 3;
            }
            loadOrders();
        });

        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnCorrespondingDay.setOnClickListener(v -> showItemSummaryDialog());

        loadOrders();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadOrders();
    }

    private void loadOrders() {
        List<DataBaseHelper.OrderRecord> rawOrders = dbHelper.getOrdersWithinDays(currentDays);
        List<DataBaseHelper.OrderRecord> orders = filterValidOrders(rawOrders, currentDays);
        currentFilteredOrders = new ArrayList<>(orders);

        int sum = 0;
        for (DataBaseHelper.OrderRecord order : orders) {
            sum += order.totalPrice;
        }
        currentTotalAmount = sum;

        String rangeLabel = currentDays == 3 ? "三天內" : (currentDays == 7 ? "一週內" : "一個月內");
        tvTotalAmount.setText(rangeLabel + "總金額：" + sum + "元（共 " + orders.size() + " 筆）");
        orderAdapter.updateData(orders);
    }

    private void showItemSummaryDialog() {
        Map<String, Integer> summaryMap = new LinkedHashMap<>();

        for (DataBaseHelper.OrderRecord order : currentFilteredOrders) {
            List<DataBaseHelper.OrderItemRecord> items = dbHelper.getOrderItems(order.id);
            if (items == null) {
                continue;
            }
            for (DataBaseHelper.OrderItemRecord item : items) {
                if (item.name == null || item.quantity <= 0) {
                    continue;
                }
                int prev = summaryMap.getOrDefault(item.name, 0);
                summaryMap.put(item.name, prev + item.quantity);
            }
        }

        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : summaryMap.entrySet()) {
            if (entry.getValue() > 0) {
                sb.append(entry.getKey()).append(" x").append(entry.getValue()).append("\n");
            }
        }

        String rangeLabel = currentDays == 3 ? "三天內" : (currentDays == 7 ? "一週內" : "一個月內");
        String message;
        if(sb.length() == 0){
            message = rangeLabel +"尚無購買紀錄\n" + rangeLabel + "總金額：0元";
        }else{
            sb.append("\n").append(rangeLabel).append("總金額：").append(currentTotalAmount).append("元");
            message = sb.toString();
        }

        new AlertDialog.Builder(this)
                .setTitle(rangeLabel + "各項購買紀錄")
                .setMessage(message)
                .setPositiveButton("確定", null)
                .show();
    }

    private List<DataBaseHelper.OrderRecord> filterValidOrders(List<DataBaseHelper.OrderRecord> rawOrders, int days) {
        List<DataBaseHelper.OrderRecord> result = new ArrayList<>();
        Calendar nowCal = Calendar.getInstance();
        Date nowDate = nowCal.getTime();

        Calendar startCal = Calendar.getInstance();
        startCal.add(Calendar.DAY_OF_YEAR, -days);
        Date startDate = startCal.getTime();

        SimpleDateFormat sdf = new SimpleDateFormat("yyyy/MM/dd/HH:mm:ss", Locale.TAIWAN);
        sdf.setLenient(false);

        for (DataBaseHelper.OrderRecord order : rawOrders) {
            Date orderDate = parseOrderDate(sdf, order.createdAt);
            if (orderDate != null && !orderDate.after(nowDate) && !orderDate.before(startDate)) {
                result.add(order);
            }
        }
        return result;
    }

    private Date parseOrderDate(SimpleDateFormat sdf, String createdAt) {
        if (createdAt == null) {
            return null;
        }
        try {
            return sdf.parse(createdAt.trim());
        } catch (ParseException e) {
            return null;
        }
    }

    private void showOrderDetailDialog(DataBaseHelper.OrderRecord order) {
        List<DataBaseHelper.OrderItemRecord> items = dbHelper.getOrderItems(order.id);
        StringBuilder sb = new StringBuilder();
        sb.append("訂單編號：#").append(order.id).append("\n");
        sb.append("客戶：").append(order.customerName).append("\n");
        sb.append("時間：").append(order.createdAt).append("\n");
        sb.append("明細：\n");
        for (DataBaseHelper.OrderItemRecord item : items) {
            sb.append(item.name)
                    .append(" x")
                    .append(item.quantity)
                    .append(" ")
                    .append(item.subtotal)
                    .append("元\n");
        }
        sb.append("總金額：").append(order.totalPrice).append("元");

        new AlertDialog.Builder(this)
                .setTitle("訂單明細 (#" + order.id + ")")
                .setMessage(sb.toString())
                .setPositiveButton("確定", null)
                .show();
    }

    private interface OnOrderClickListener {
        void onOrderClick(DataBaseHelper.OrderRecord order);
    }

    private static class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.OrderViewHolder> {

        private final List<DataBaseHelper.OrderRecord> data;
        private final OnOrderClickListener listener;

        OrderAdapter(List<DataBaseHelper.OrderRecord> data, OnOrderClickListener listener) {
            this.data = data;
            this.listener = listener;
        }

        void updateData(List<DataBaseHelper.OrderRecord> newData) {
            data.clear();
            data.addAll(newData);
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public OrderViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View v = LayoutInflater.from(parent.getContext())
                    .inflate(android.R.layout.simple_list_item_1, parent, false);
            return new OrderViewHolder(v);
        }

        @Override
        public void onBindViewHolder(@NonNull OrderViewHolder holder, int position) {
            DataBaseHelper.OrderRecord order = data.get(position);
            String line = "#" + order.id + "  " + order.createdAt + "  " + order.customerName + "  " + order.totalPrice + "元";
            holder.tvLine.setText(line);
            holder.itemView.setOnClickListener(v -> listener.onOrderClick(order));
        }

        @Override
        public int getItemCount() {
            return data.size();
        }

        static class OrderViewHolder extends RecyclerView.ViewHolder {
            final TextView tvLine;

            OrderViewHolder(@NonNull View itemView) {
                super(itemView);
                tvLine = itemView.findViewById(android.R.id.text1);
            }
        }
    }
}