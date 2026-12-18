package com.example.soskhancap.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.soskhancap.R;
import com.example.soskhancap.data.AuthManager;
import com.example.soskhancap.data.SosDbHelper;
import com.example.soskhancap.model.ContactItem;
import com.example.soskhancap.util.InsetHelper;

import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private AuthManager authManager;
    private SosDbHelper dbHelper;
    private TextView tvUserEmail;
    private TextView tvStatus;
    private ImageButton btnLogout;
    private LinearLayout btnSos;
    private LinearLayout cardContacts;
    private LinearLayout cardHistory;
    private LinearLayout cardSettings;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authManager = new AuthManager();
        // Bảo vệ màn hình chính: nếu phiên đăng nhập không còn thì quay về LoginActivity
        if (!authManager.isLoggedIn()) {
            backToLogin();
            return;
        }

        setContentView(R.layout.activity_main);
        InsetHelper.applySystemBarPadding(findViewById(R.id.rootMain));

        dbHelper = new SosDbHelper(this);
        bindViews();
        bindEvents();
        tvUserEmail.setText(authManager.getCurrentEmail());
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Cập nhật lại trạng thái người thân mỗi khi quay về từ ContactsActivity
        refreshContactStatus();
    }

    private void bindViews() {
        tvUserEmail = findViewById(R.id.tvUserEmail);
        tvStatus = findViewById(R.id.tvStatus);
        btnLogout = findViewById(R.id.btnLogout);
        btnSos = findViewById(R.id.btnSos);
        cardContacts = findViewById(R.id.cardContacts);
        cardHistory = findViewById(R.id.cardHistory);
        cardSettings = findViewById(R.id.cardSettings);
    }

    private void bindEvents() {
        btnSos.setOnClickListener(v -> Toast.makeText(
                MainActivity.this,
                "Chức năng đếm ngược 5 giây và gửi SOS sẽ kích hoạt ở Giai đoạn 3.",
                Toast.LENGTH_SHORT
        ).show());

        cardContacts.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, ContactsActivity.class)));

        cardHistory.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, HistoryActivity.class)));

        cardSettings.setOnClickListener(v ->
                startActivity(new Intent(MainActivity.this, SettingsActivity.class)));

        btnLogout.setOnClickListener(v -> confirmLogout());
    }

    private void refreshContactStatus() {
        ArrayList<ContactItem> contacts = dbHelper.getAllContacts();
        if (contacts.isEmpty()) {
            tvStatus.setText("Chưa chọn người thân · Bấm Danh bạ để thêm");
        } else {
            ContactItem primary = contacts.get(0);
            tvStatus.setText("Sẵn sàng · " + contacts.size() + "/2 người thân (Chính: " + primary.getName() + ")");
        }
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
                .setTitle("Đăng xuất")
                .setMessage("Bạn có chắc muốn đăng xuất khỏi tài khoản hiện tại?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Đăng xuất", (dialog, which) -> {
                    authManager.logout();
                    backToLogin();
                })
                .show();
    }

    private void backToLogin() {
        Intent intent = new Intent(MainActivity.this, LoginActivity.class);
        // Xóa chồng Activity cũ để người dùng không bấm Back quay lại sau khi đăng xuất
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }
}
