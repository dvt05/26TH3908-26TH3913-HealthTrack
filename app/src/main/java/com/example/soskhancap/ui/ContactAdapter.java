package com.example.soskhancap.ui;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.Button;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.core.content.ContextCompat;

import com.example.soskhancap.R;
import com.example.soskhancap.model.ContactItem;

import java.util.ArrayList;

public class ContactAdapter extends BaseAdapter {

    public interface ContactActionListener {
        void onSetPrimary(ContactItem item);
        void onDelete(ContactItem item);
    }

    private final Context context;
    private final ArrayList<ContactItem> contacts;
    private final ContactActionListener listener;

    public ContactAdapter(Context context, ArrayList<ContactItem> contacts, ContactActionListener listener) {
        this.context = context;
        this.contacts = contacts;
        this.listener = listener;
    }

    public void updateData(ArrayList<ContactItem> newList) {
        contacts.clear();
        contacts.addAll(newList);
        notifyDataSetChanged();
    }

    @Override
    public int getCount() {
        return contacts.size();
    }

    @Override
    public ContactItem getItem(int position) {
        return contacts.get(position);
    }

    @Override
    public long getItemId(int position) {
        return contacts.get(position).getId();
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;
        if (convertView == null) {
            convertView = LayoutInflater.from(context).inflate(R.layout.item_contact, parent, false);
            holder = new ViewHolder(convertView);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        ContactItem item = getItem(position);
        holder.tvName.setText(item.getName());
        holder.tvPhone.setText(item.getPhone());

        if (item.isPrimary()) {
            holder.tvRole.setText("Người liên hệ chính · Nhận SMS & Cuộc gọi");
            holder.tvRole.setBackgroundResource(R.drawable.bg_badge_primary);
            holder.tvRole.setTextColor(ContextCompat.getColor(context, R.color.sos_red));
            holder.btnSetPrimary.setVisibility(View.GONE);
        } else {
            holder.tvRole.setText("Người liên hệ phụ · Nhận SMS");
            holder.tvRole.setBackgroundResource(R.drawable.bg_badge_secondary);
            holder.tvRole.setTextColor(ContextCompat.getColor(context, R.color.text_secondary));
            holder.btnSetPrimary.setVisibility(View.VISIBLE);
        }

        holder.btnSetPrimary.setOnClickListener(v -> listener.onSetPrimary(item));
        holder.btnDelete.setOnClickListener(v -> listener.onDelete(item));

        return convertView;
    }

    // ViewHolder giữ tham chiếu View để ListView không phải gọi findViewById lặp lại khi cuộn
    private static class ViewHolder {
        final TextView tvRole;
        final TextView tvName;
        final TextView tvPhone;
        final Button btnSetPrimary;
        final ImageButton btnDelete;

        ViewHolder(View view) {
            tvRole = view.findViewById(R.id.tvContactRole);
            tvName = view.findViewById(R.id.tvContactName);
            tvPhone = view.findViewById(R.id.tvContactPhone);
            btnSetPrimary = view.findViewById(R.id.btnSetPrimary);
            btnDelete = view.findViewById(R.id.btnDeleteContact);
        }
    }
}
