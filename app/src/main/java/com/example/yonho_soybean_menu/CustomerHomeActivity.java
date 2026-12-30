package com.example.yonho_soybean_menu;

import android.content.Intent;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.os.Bundle;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

public class CustomerHomeActivity extends AppCompatActivity {

    public static final String EXTRA_SELECTED_ITEMS = "selected_items";
    public static final String EXTRA_RESET_CART = "reset_cart";

    private ImageButton btnCart;
    private Button btnLogout;

    private List<MenuSpecRow> menuRows;
    private MenuAdapter menuAdapter;

    public static final String EXTRA_USERNAME = "EXTRA_USERNAME";
    private String currentUsername = "customer";

    TextView title_intro_tv;

    private final ActivityResultLauncher<Intent> billingLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                    boolean resetCart = result.getData().getBooleanExtra(EXTRA_RESET_CART, false);
                    if (resetCart) {
                        resetAllQuantities();
                        return;
                    }
                }
                refreshCartSummary(menuRows);
                if (menuAdapter != null) {
                    menuAdapter.notifyDataSetChanged();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_customer_home);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        btnCart = findViewById(R.id.cart_btn);
        btnLogout = findViewById(R.id.log_out_menupage_btn);

        setupMenuRecyclerView();
        setupActions();

        if (getIntent().getBooleanExtra(EXTRA_RESET_CART, false)) {
            resetAllQuantities();
        } else {
            refreshCartSummary(menuRows);
        }

        String extraUsername = getIntent().getStringExtra(EXTRA_USERNAME);
        if (extraUsername != null && !extraUsername.trim().isEmpty()) {
            currentUsername = extraUsername.trim();
        }

        title_intro_tv = findViewById(R.id.customer_home_page_who_intro_tv);
        updateWhoIntroText();

    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        if (intent == null) {
            return;
        }

        String newUsername = intent.getStringExtra(EXTRA_USERNAME);
        if (newUsername != null && !newUsername.trim().isEmpty()) {
            currentUsername = newUsername.trim();
            updateWhoIntroText();
        }

        if (intent.getBooleanExtra(EXTRA_RESET_CART, false)) {
            resetAllQuantities();
        }
    }

    private void updateWhoIntroText(){
        if(title_intro_tv != null){
            title_intro_tv.setText("Hi！ 現在登入的是 " + currentUsername + "！");
        }
    }
    private void setupActions() {
        btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });

        btnCart.setOnClickListener(v -> {
            ArrayList<MenuSpecRow> selectedItems = getSelectedItems();
            if (selectedItems.isEmpty()) {
                Toast.makeText(this, "請先選擇至少一項餐點", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(this, CustomerBillingActivity.class);
            intent.putExtra(EXTRA_SELECTED_ITEMS, selectedItems);
            intent.putExtra(EXTRA_USERNAME, currentUsername);
            billingLauncher.launch(intent);
        });
    }

    private List<MenuSpecRow> buildMenuRows() {
        List<MenuSpecRow> rows = new ArrayList<>();

        rows.add(MenuSpecRow.header("熱飲"));
        rows.add(MenuSpecRow.dish("熱飲", "熱豆漿", 20, R.drawable.hotsoy));
        rows.add(MenuSpecRow.dish("熱飲", "鹹豆漿", 30, R.drawable.hotsoy));
        rows.add(MenuSpecRow.dish("熱飲", "熱米漿", 30, R.drawable.peanut_rice_milk));

        rows.add(MenuSpecRow.header("冰飲"));
        rows.add(MenuSpecRow.dish("冰飲", "冰豆漿", 25, R.drawable.ice_soymilk));
        rows.add(MenuSpecRow.dish("冰飲", "奶茶", 30, R.drawable.ice_milk_tea));
        rows.add(MenuSpecRow.dish("冰飲", "杏仁茶", 30, R.drawable.ice_almond_tea));

        rows.add(MenuSpecRow.header("蒸物"));
        rows.add(MenuSpecRow.dish("蒸物", "肉包", 25, R.drawable.bao));
        rows.add(MenuSpecRow.dish("蒸物", "饅頭", 20, R.drawable.steamed_bun));
        rows.add(MenuSpecRow.dish("蒸物", "刈包", 55, R.drawable.guabao));

        rows.add(MenuSpecRow.header("蛋餅"));
        rows.add(MenuSpecRow.dish("蛋餅", "原味蛋餅", 30, R.drawable.egg_pancake_oringinal));
        rows.add(MenuSpecRow.dish("蛋餅", "油條蛋餅", 35, R.drawable.fried_dough_stick_egg_cake));
        rows.add(MenuSpecRow.dish("蛋餅", "肉鬆蛋餅", 35, R.drawable.egg_pancake_pork_floss_pancake));

        rows.add(MenuSpecRow.header("點心"));
        rows.add(MenuSpecRow.dish("點心", "油條", 20, R.drawable.dough_sticks));
        rows.add(MenuSpecRow.dish("點心", "燒餅", 20, R.drawable.shaobing));
        rows.add(MenuSpecRow.dish("點心", "蘿蔔糕", 30, R.drawable.turnip_cake));

        return rows;
    }

    private void setupMenuRecyclerView() {
        RecyclerView rvMenu = findViewById(R.id.rv_Menu);
        GridLayoutManager glm = new GridLayoutManager(this, 3);

        menuRows = buildMenuRows();

        menuAdapter = new MenuAdapter(menuRows, (allRows, changedRow) -> refreshCartSummary(allRows));

        glm.setSpanSizeLookup(new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return menuAdapter.getItemViewType(position) == MenuSpecRow.TYPE_HEADER ? 3 : 1;
            }
        });

        rvMenu.setLayoutManager(glm);
        rvMenu.setAdapter(menuAdapter);
    }

    private void refreshCartSummary(List<MenuSpecRow> rows) {
        int totalQty = 0;
        if (rows != null) {
            for (MenuSpecRow r : rows) {
                if (r.getType() == MenuSpecRow.TYPE_ITEM && r.getQuantity() > 0) {
                    totalQty += r.getQuantity();
                }
            }
        }
        if (btnCart != null) {
            int tintColor = totalQty > 0 ? Color.parseColor("#2E7D32") : Color.parseColor("#1E88E5");
            btnCart.setBackgroundTintList(ColorStateList.valueOf(tintColor));
        }
    }

    private ArrayList<MenuSpecRow> getSelectedItems() {
        ArrayList<MenuSpecRow> selected = new ArrayList<>();
        if (menuRows == null) {
            return selected;
        }
        for (MenuSpecRow row : menuRows) {
            if (row.getType() == MenuSpecRow.TYPE_ITEM && row.getQuantity() > 0) {
                selected.add(row);
            }
        }
        return selected;
    }

    private void resetAllQuantities() {
        if (menuRows != null) {
            for (MenuSpecRow row : menuRows) {
                if (row.getType() == MenuSpecRow.TYPE_ITEM) {
                    row.setQuantity(0);
                }
            }
        }
        if (menuAdapter != null) {
            menuAdapter.notifyDataSetChanged();
        }
        refreshCartSummary(menuRows);
    }
}