package com.example.studymate.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.studymate.R;
import com.example.studymate.models.Contact;

import java.util.List;

public class ContactAdapter extends ArrayAdapter<Contact> {

    public interface ContactListener {
        void onSendEmail(Contact contact);
        void onEditContact(Contact contact);
        void onDeleteContact(Contact contact);
    }

    private final Context context;
    private final List<Contact> contacts;
    private final ContactListener listener;

    public ContactAdapter(Context context, List<Contact> contacts, ContactListener listener) {
        super(context, 0, contacts);
        this.context = context;
        this.contacts = contacts;
        this.listener = listener;
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(context)
                    .inflate(R.layout.item_contact, parent, false);
        }

        Contact contact = contacts.get(position);

        ImageView imgContact = convertView.findViewById(R.id.imgContact);
        TextView tvName = convertView.findViewById(R.id.tvContactName);
        TextView tvSubject = convertView.findViewById(R.id.tvContactSubject);
        TextView tvEmail = convertView.findViewById(R.id.tvContactEmail);
        ImageButton btnEmail = convertView.findViewById(R.id.btnSendEmail);
        ImageButton btnEdit = convertView.findViewById(R.id.btnEditContact);
        ImageButton btnDelete = convertView.findViewById(R.id.btnDeleteContact);

        imgContact.setImageResource(R.drawable.ic_professor);
        tvName.setText(contact.getName());
        tvSubject.setText(contact.getSubject() != null && !contact.getSubject().isEmpty()
                ? contact.getSubject() : "Predmet nije unesen");
        tvEmail.setText(contact.getEmail() != null && !contact.getEmail().isEmpty()
                ? contact.getEmail() : "Email nije unesen");

        btnEmail.setOnClickListener(v -> listener.onSendEmail(contact));
        btnEdit.setOnClickListener(v -> listener.onEditContact(contact));
        btnDelete.setOnClickListener(v -> listener.onDeleteContact(contact));

        return convertView;
    }
}
