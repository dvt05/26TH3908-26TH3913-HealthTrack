package com.example.soskhancap.data;

import com.google.firebase.FirebaseNetworkException;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException;
import com.google.firebase.auth.FirebaseAuthInvalidUserException;
import com.google.firebase.auth.FirebaseAuthUserCollisionException;
import com.google.firebase.auth.FirebaseUser;

public class AuthManager {

    public interface AuthCallback {
        void onSuccess();
        void onError(String message);
    }

    private final FirebaseAuth firebaseAuth;

    public AuthManager() {
        // Đóng gói FirebaseAuth trong lớp riêng để Activity chỉ lo giao diện
        this.firebaseAuth = FirebaseAuth.getInstance();
    }

    public boolean isLoggedIn() {
        return firebaseAuth.getCurrentUser() != null;
    }

    public String getCurrentEmail() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        return (user != null && user.getEmail() != null) ? user.getEmail() : "";
    }

    public String getCurrentUid() {
        FirebaseUser user = firebaseAuth.getCurrentUser();
        return user != null ? user.getUid() : "";
    }

    public void login(String email, String password, AuthCallback callback) {
        firebaseAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onError(toVietnameseError(task.getException()));
                    }
                });
    }

    public void register(String email, String password, AuthCallback callback) {
        firebaseAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onError(toVietnameseError(task.getException()));
                    }
                });
    }

    public void logout() {
        firebaseAuth.signOut();
    }

    // Chuyển mã lỗi tiếng Anh của Firebase sang tiếng Việt dễ hiểu cho người dùng
    private String toVietnameseError(Exception e) {
        if (e == null) {
            return "Đã xảy ra lỗi không xác định.";
        }
        if (e instanceof FirebaseNetworkException) {
            return "Không có kết nối mạng. Vui lòng kiểm tra Wi-Fi hoặc 4G.";
        }
        if (e instanceof FirebaseAuthUserCollisionException) {
            return "Email này đã được đăng ký trước đó.";
        }
        if (e instanceof FirebaseAuthInvalidUserException) {
            return "Tài khoản không tồn tại. Hãy chuyển sang tab Đăng ký.";
        }
        if (e instanceof FirebaseAuthInvalidCredentialsException) {
            return "Email hoặc mật khẩu không chính xác.";
        }
        String raw = e.getMessage();
        if (raw != null && raw.contains("CONFIGURATION_NOT_FOUND")) {
            return "Chưa bật đăng nhập Email/Password trên Firebase Console.";
        }
        return "Xác thực thất bại: " + (raw != null ? raw : "Vui lòng thử lại.");
    }
}
