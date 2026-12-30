package com.example.yonho_soybean_menu;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.View.OnClickListener;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class MainActivity extends AppCompatActivity implements OnClickListener {
    EditText et_usr_name_input, et_usr_password_input;
    Button btn_usr_check;

    DataBaseHelper dbhelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;

        });

        et_usr_name_input = findViewById(R.id.et_usr_name_login);
        et_usr_password_input = findViewById(R.id.et_usr_pswd_login);
        btn_usr_check = findViewById(R.id.main_login_btn);

        dbhelper = new DataBaseHelper(this);

        btn_usr_check.setOnClickListener(this);
    }


    @Override
    public void onClick(View v) {

        if (v.getId() != R.id.main_login_btn) {
            return;
        }

        String username = et_usr_name_input.getText().toString().trim();
        String password = et_usr_password_input.getText().toString();


        if (username.isEmpty() || password.isEmpty()) {
            Toast.makeText(this, "請輸入帳號與密碼", Toast.LENGTH_SHORT).show();
            return;
        }

        String role = dbhelper.input_authenticate(username, password);

        if (role == null) {
            Toast.makeText(this, "帳號或密碼錯誤", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent intent;
        if ("staff".equals(role)) {
            intent = new Intent(MainActivity.this, StaffHomeActivity.class);
        } else {
            intent = new Intent(MainActivity.this, CustomerHomeActivity.class);
        }

        intent.putExtra("EXTRA_USERNAME", username);
        intent.putExtra("EXTRA_ROLE", role);
        startActivity(intent);
        finish();

    }
}