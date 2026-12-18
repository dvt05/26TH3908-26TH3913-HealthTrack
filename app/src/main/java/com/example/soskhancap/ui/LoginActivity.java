package com.example.soskhancap.ui;

import android.content.Intent;
import android.os.Bundle;
import android.util.Patterns;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.soskhancap.R;
import com.example.soskhancap.data.AuthManager;
import com.example.soskhancap.util.InsetHelper;

public class LoginActivity extends AppCompatActivity {

    private AuthManager authManager;
    private boolean isRegisterMode = false;

    private TextView tabLogin;
    private TextView tabRegister;
    private EditText edtEmail;
    private EditText edtPassword;
    private EditText edtConfirmPassword;
    private TextView tvError;
    private ProgressBar progressAuth;
    private Button btnSubmit;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        authManager = new AuthManager();
        // Nếu đã đăng nhập trước đó thì vào thẳng màn hình chính để không mất thời gian trong lúc khẩn cấp
        if (authManager.isLoggedIn()) {
            openMainAndFinish();
            return;
        }

        setContentView(R.layout.activity_login);
        InsetHelper.applySystemBarPadding(findViewById(R.id.rootLogin));

        bindViews();
        bindEvents();
    }

    private void bindViews() {
        tabLogin = findViewById(R.id.tabLogin);
        tabRegister = findViewById(R.id.tabRegister);
        edtEmail = findViewById(R.id.edtEmail);
        edtPassword = findViewById(R.id.edtPassword);
        edtConfirmPassword = findViewById(R.id.edtConfirmPassword);
        tvError = findViewById(R.id.tvError);
        progressAuth = findViewById(R.id.progressAuth);
        btnSubmit = findViewById(R.id.btnSubmit);
    }

    private void bindEvents() {
        tabLogin.setOnClickListener(v -> switchMode(false));
        tabRegister.setOnClickListener(v -> switchMode(true));
        btnSubmit.setOnClickListener(v -> handleSubmit());
    }

    private void switchMode(boolean registerMode) {
        isRegisterMode = registerMode;
        hideError();

        if (registerMode) {
            tabRegister.setBackgroundResource(R.drawable.bg_segment_active);
            tabRegister.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tabLogin.setBackground(null);
            tabLogin.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            edtConfirmPassword.setVisibility(View.VISIBLE);
            btnSubmit.setText(R.string.btn_register);
        } else {
            tabLogin.setBackgroundResource(R.drawable.bg_segment_active);
            tabLogin.setTextColor(ContextCompat.getColor(this, R.color.text_primary));
            tabRegister.setBackground(null);
            tabRegister.setTextColor(ContextCompat.getColor(this, R.color.text_secondary));
            edtConfirmPassword.setVisibility(View.GONE);
            btnSubmit.setText(R.string.btn_login);
        }
    }

    private void handleSubmit() {
        hideError();
        String email = edtEmail.getText().toString().trim();
        String password = edtPassword.getText().toString();
        String confirm = edtConfirmPassword.getText().toString();

        if (email.isEmpty() || !Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            showError("Vui lòng nhập địa chỉ email hợp lệ.");
            return;
        }
        if (password.length() < 6) {
            showError("Mật khẩu cần tối thiểu 6 ký tự.");
            return;
        }
        if (isRegisterMode && !password.equals(confirm)) {
            showError("Mật khẩu nhập lại không khớp.");
            return;
        }

        setLoading(true);
        AuthManager.AuthCallback callback = new AuthManager.AuthCallback() {
            @Override
            public void onSuccess() {
                setLoading(false);
                String msg = isRegisterMode ? "Đăng ký thành công!" : "Đăng nhập thành công!";
                Toast.makeText(LoginActivity.this, msg, Toast.LENGTH_SHORT).show();
                openMainAndFinish();
            }

            @Override
            public void onError(String message) {
                setLoading(false);
                showError(message);
            }
        };

        if (isRegisterMode) {
            authManager.register(email, password, callback);
        } else {
            authManager.login(email, password, callback);
        }
    }

    private void setLoading(boolean loading) {
        progressAuth.setVisibility(loading ? View.VISIBLE : View.GONE);
        // Khóa nút khi đang gọi mạng để tránh người dùng bấm gửi 2 lần liên tiếp
        btnSubmit.setEnabled(!loading);
        tabLogin.setEnabled(!loading);
        tabRegister.setEnabled(!loading);
    }

    private void showError(String message) {
        tvError.setText(message);
        tvError.setVisibility(View.VISIBLE);
    }

    private void hideError() {
        tvError.setVisibility(View.GONE);
    }

    private void openMainAndFinish() {
        startActivity(new Intent(LoginActivity.this, MainActivity.class));
        // Đóng LoginActivity để bấm nút Back ở MainActivity không bị quay ngược lại trang đăng nhập
        finish();
    }
}
