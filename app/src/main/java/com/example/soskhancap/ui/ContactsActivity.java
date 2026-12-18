package com.example.soskhancap.ui;

import android.Manifest;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.ContactsContract;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.soskhancap.R;
import com.example.soskhancap.data.SosDbHelper;
import com.example.soskhancap.model.ContactItem;
import com.example.soskhancap.util.InsetHelper;
import com.example.soskhancap.util.PermissionHelper;

import java.util.ArrayList;

public class ContactsActivity extends AppCompatActivity {

    private SosDbHelper dbHelper;
    private ContactAdapter adapter;

    private TextView tvContactCount;
    private Button btnPickContact;
    private Button btnAddManual;
    private ListView lvContacts;
    private LinearLayout layoutEmpty;

    private final ActivityResultLauncher<String> requestContactPermission =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchSystemContactPicker();
                } else {
                    // Không crash khi bị từ chối quyền: giải thích rõ và cho phép thử lại hoặc dùng nút Nhập số tay
                    PermissionHelper.showDeniedDialog(
                            this,
                            "Cần quyền đọc danh bạ",
                            "App cần quyền Danh bạ để chọn nhanh số người thân. Bạn vẫn có thể bấm \"Nhập số tay\" nếu chưa muốn cấp quyền.",
                            this::requestAndPickContact
                    );
                }
            });

    private final ActivityResultLauncher<Intent> pickContactLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() != RESULT_OK || result.getData() == null) {
                    return;
                }
                Uri contactUri = result.getData().getData();
                if (contactUri != null) {
                    readPickedContact(contactUri);
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_contacts);
        InsetHelper.applySystemBarPadding(findViewById(R.id.rootContacts));

        dbHelper = new SosDbHelper(this);
        bindViews();
        setupList();
        bindEvents();
        refreshContacts();
    }

    private void bindViews() {
        tvContactCount = findViewById(R.id.tvContactCount);
        btnPickContact = findViewById(R.id.btnPickContact);
        btnAddManual = findViewById(R.id.btnAddManual);
        lvContacts = findViewById(R.id.lvContacts);
        layoutEmpty = findViewById(R.id.layoutEmptyContacts);
    }

    private void setupList() {
        adapter = new ContactAdapter(this, new ArrayList<>(), new ContactAdapter.ContactActionListener() {
            @Override
            public void onSetPrimary(ContactItem item) {
                dbHelper.setPrimaryContact(item.getId());
                refreshContacts();
                Toast.makeText(ContactsActivity.this, "Đã đặt " + item.getName() + " làm Người chính", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onDelete(ContactItem item) {
                confirmDelete(item);
            }
        });
        lvContacts.setAdapter(adapter);
    }

    private void bindEvents() {
        findViewById(R.id.btnBack).setOnClickListener(v -> finish());
        btnPickContact.setOnClickListener(v -> {
            if (isLimitReached()) {
                return;
            }
            requestAndPickContact();
        });
        btnAddManual.setOnClickListener(v -> {
            if (isLimitReached()) {
                return;
            }
            showManualInputDialog();
        });
    }

    private boolean isLimitReached() {
        if (dbHelper.getContactCount() >= SosDbHelper.MAX_CONTACTS) {
            Toast.makeText(this, "Chỉ được lưu tối đa 2 người thân khẩn cấp.", Toast.LENGTH_SHORT).show();
            return true;
        }
        return false;
    }

    private void requestAndPickContact() {
        if (PermissionHelper.hasPermission(this, Manifest.permission.READ_CONTACTS)) {
            launchSystemContactPicker();
        } else {
            requestContactPermission.launch(Manifest.permission.READ_CONTACTS);
        }
    }

    private void launchSystemContactPicker() {
        // Dùng Phone.CONTENT_URI để lấy thẳng tên và số điện thoại đã chọn trong 1 bước
        Intent intent = new Intent(Intent.ACTION_PICK, ContactsContract.CommonDataKinds.Phone.CONTENT_URI);
        pickContactLauncher.launch(intent);
    }

    private void readPickedContact(Uri contactUri) {
        String[] projection = {
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
        };
        try (Cursor cursor = getContentResolver().query(contactUri, projection, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String name = cursor.getString(0);
                String phone = cursor.getString(1);
                saveNewContact(name, phone);
            }
        } catch (Exception e) {
            Toast.makeText(this, "Không đọc được thông tin liên hệ vừa chọn.", Toast.LENGTH_SHORT).show();
        }
    }

    private void showManualInputDialog() {
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        container.setPadding(pad, pad / 2, pad, 0);

        EditText edtName = new EditText(this);
        edtName.setHint("Tên người thân (VD: Mẹ, Bố)");
        container.addView(edtName);

        EditText edtPhone = new EditText(this);
        edtPhone.setHint("Số điện thoại (VD: 0901234567)");
        edtPhone.setInputType(InputType.TYPE_CLASS_PHONE);
        container.addView(edtPhone);

        new AlertDialog.Builder(this)
                .setTitle("Thêm người thân thủ công")
                .setView(container)
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Lưu", (dialog, which) -> {
                    String name = edtName.getText().toString().trim();
                    String phone = edtPhone.getText().toString().trim();
                    saveNewContact(name, phone);
                })
                .show();
    }

    private void saveNewContact(String name, String rawPhone) {
        String normalized = SosDbHelper.normalizePhone(rawPhone);
        if (normalized.length() < 9) {
            Toast.makeText(this, "Số điện thoại không hợp lệ (cần tối thiểu 9 chữ số).", Toast.LENGTH_SHORT).show();
            return;
        }
        // Không cho lưu số đường dây nóng khẩn cấp quốc gia để đảm bảo app không tự gọi 113/114/115
        if ("113".equals(normalized) || "114".equals(normalized) || "115".equals(normalized)) {
            Toast.makeText(this, "Không thêm số 113/114/115 vào danh bạ tự động.", Toast.LENGTH_SHORT).show();
            return;
        }

        long res = dbHelper.addContact(name, normalized);
        if (res == -1) {
            Toast.makeText(this, "Đã đủ tối đa 2 người thân.", Toast.LENGTH_SHORT).show();
        } else if (res == -2) {
            Toast.makeText(this, "Số điện thoại này đã có trong danh sách.", Toast.LENGTH_SHORT).show();
        } else if (res > 0) {
            refreshContacts();
            Toast.makeText(this, "Đã thêm người thân khẩn cấp.", Toast.LENGTH_SHORT).show();
        } else {
            Toast.makeText(this, "Không thể lưu người thân. Vui lòng thử lại.", Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmDelete(ContactItem item) {
        new AlertDialog.Builder(this)
                .setTitle("Xóa người thân?")
                .setMessage("Xóa " + item.getName() + " (" + item.getPhone() + ") khỏi danh sách SOS?")
                .setNegativeButton("Hủy", null)
                .setPositiveButton("Xóa", (dialog, which) -> {
                    dbHelper.deleteContact(item.getId());
                    refreshContacts();
                    Toast.makeText(this, "Đã xóa " + item.getName(), Toast.LENGTH_SHORT).show();
                })
                .show();
    }

    private void refreshContacts() {
        ArrayList<ContactItem> list = dbHelper.getAllContacts();
        adapter.updateData(list);

        int count = list.size();
        tvContactCount.setText(count + "/" + SosDbHelper.MAX_CONTACTS);

        boolean isEmpty = list.isEmpty();
        lvContacts.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        layoutEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);

        boolean canAdd = count < SosDbHelper.MAX_CONTACTS;
        btnPickContact.setAlpha(canAdd ? 1f : 0.45f);
        btnAddManual.setAlpha(canAdd ? 1f : 0.45f);
    }
}
