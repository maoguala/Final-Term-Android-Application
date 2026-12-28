package com.example.yonho_soybean_menu;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class ThanksBillingActivity extends AppCompatActivity {

    public static final String EXTRA_ORDER_ID = "order_id";
    public static final String EXTRA_TOTAL_PRICE = "total_price";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.thanks_billing_page);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        TextView tvOrderInfo = findViewById(R.id.tv_thanks_order_info);
        Button btnBackHome = findViewById(R.id.btn_back_home_from_thanks);

        long orderId = getIntent().getLongExtra(EXTRA_ORDER_ID, -1L);
        int totalPrice = getIntent().getIntExtra(EXTRA_TOTAL_PRICE, 0);

        if (orderId > 0) {
            tvOrderInfo.setText("訂單編號：#" + orderId + "\n總金額：" + totalPrice + " 元");
        } else {
            tvOrderInfo.setText("總金額：" + totalPrice + " 元");
        }

        btnBackHome.setOnClickListener(v -> returnToCustomerHome());
    }

    private void returnToCustomerHome() {
        Intent intent = new Intent(this, CustomerHomeActivity.class);
        intent.putExtra(CustomerHomeActivity.EXTRA_RESET_CART, true);
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }
}