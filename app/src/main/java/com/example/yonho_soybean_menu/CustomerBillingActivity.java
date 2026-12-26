package com.example.yonho_soybean_menu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class CustomerBillingActivity extends AppCompatActivity {

    private ArrayList<MenuSpecRow> selectedItems;
    private int totalPrice;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_billing_page);

        TextView tvItems = findViewById(R.id.tv_billing_items);
        TextView tvTotal = findViewById(R.id.tv_billing_total);
        Button btnBack = findViewById(R.id.btn_back_to_menu);
        Button btnConfirm = findViewById(R.id.btn_confirm_order);

        String username = getIntent().getStringExtra(CustomerHomeActivity.EXTRA_USERNAME);
        if (username == null || username.trim().isEmpty()) {
            username = "customer";
        }
        final String finalUsername = username.trim();

        Object raw = getIntent().getSerializableExtra(CustomerHomeActivity.EXTRA_SELECTED_ITEMS);
        selectedItems = new ArrayList<>();
        if (raw instanceof ArrayList<?>) {
            for (Object obj : (ArrayList<?>) raw) {
                if (obj instanceof MenuSpecRow) {
                    selectedItems.add((MenuSpecRow) obj);
                }
            }
        }

        StringBuilder summary = new StringBuilder();
        totalPrice = 0;
        for (MenuSpecRow item : selectedItems) {
            int subtotal = item.getPrice() * item.getQuantity();
            totalPrice += subtotal;
            summary.append(item.getName())
                    .append(" x ")
                    .append(item.getQuantity())
                    .append(" = ")
                    .append(subtotal)
                    .append(" 元\n");
        }

        tvItems.setText(summary.length() == 0 ? "目前沒有已選餐點" : summary.toString());
        tvTotal.setText("總金額：" + totalPrice + " 元");

        btnBack.setOnClickListener(v -> {
            setResult(RESULT_CANCELED);
            finish();
        });

        btnConfirm.setOnClickListener(v -> {
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "購物車為空", Toast.LENGTH_SHORT).show();
                return;
            }

            DataBaseHelper dbHelper = new DataBaseHelper(this);
            long orderId = dbHelper.insertOrder(finalUsername, totalPrice, selectedItems);
            if (orderId == -1L) {
                Toast.makeText(this, "訂單寫入失敗，請稍後再試", Toast.LENGTH_SHORT).show();
                return;
            }

            Intent thanksIntent = new Intent(this, ThanksBillingActivity.class);
            thanksIntent.putExtra(ThanksBillingActivity.EXTRA_ORDER_ID, orderId);
            thanksIntent.putExtra(ThanksBillingActivity.EXTRA_TOTAL_PRICE, totalPrice);
            startActivity(thanksIntent);
            finish();
        });
    }
}