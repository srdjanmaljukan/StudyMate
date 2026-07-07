package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.SearchView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.fragment.app.Fragment;

import com.example.studymate.R;
import com.example.studymate.adapters.ContactAdapter;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.Contact;
import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class ContactsFragment extends Fragment implements ContactAdapter.ContactListener {

    private ListView listView;
    private TextView tvEmpty;
    private SearchView searchView;
    private FloatingActionButton fabAddContact;

    private DatabaseManager dbManager;
    private ContactAdapter adapter;
    private List<Contact> contactList;

    public ContactsFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_contacts, container, false);

        dbManager = new DatabaseManager(requireContext());
        listView = view.findViewById(R.id.listViewContacts);
        tvEmpty = view.findViewById(R.id.tvEmpty);
        searchView = view.findViewById(R.id.searchViewContacts);
        fabAddContact = view.findViewById(R.id.fabAddContact);

        loadContacts();

        searchView.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String query) { return false; }

            @Override
            public boolean onQueryTextChange(String newText) {
                if (newText.isEmpty()) {
                    loadContacts();
                } else {
                    contactList = dbManager.searchContacts(newText);
                    adapter = new ContactAdapter(requireContext(), contactList, ContactsFragment.this);
                    listView.setAdapter(adapter);
                }
                return true;
            }
        });

        fabAddContact.setOnClickListener(v -> showAddContactDialog(null));

        return view;
    }

    private void loadContacts() {
        contactList = dbManager.getAllContacts();

        if (contactList.isEmpty()) {
            listView.setVisibility(View.GONE);
            tvEmpty.setVisibility(View.VISIBLE);
        } else {
            listView.setVisibility(View.VISIBLE);
            tvEmpty.setVisibility(View.GONE);
        }

        adapter = new ContactAdapter(requireContext(), contactList, this);
        listView.setAdapter(adapter);
    }

    private void showAddContactDialog(Contact existingContact) {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_add_contact, null);

        EditText etName = dialogView.findViewById(R.id.etContactName);
        EditText etEmail = dialogView.findViewById(R.id.etContactEmail);
        EditText etSubject = dialogView.findViewById(R.id.etContactSubject);

        if (existingContact != null) {
            etName.setText(existingContact.getName());
            etEmail.setText(existingContact.getEmail());
            etSubject.setText(existingContact.getSubject());
        }

        String title = existingContact != null ? "Uredi kontakt" : "Dodaj kontakt";

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle(title)
                .setView(dialogView)
                .setPositiveButton(existingContact != null ? "Sačuvaj" : "Dodaj", null)
                .setNegativeButton("Otkaži", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String name = etName.getText().toString().trim();
                String email = etEmail.getText().toString().trim();
                String subject = etSubject.getText().toString().trim();

                if (name.isEmpty()) {
                    etName.setError("Ime je obavezno");
                    etName.requestFocus();
                    return;
                }

                if (existingContact != null) {
                    existingContact.setName(name);
                    existingContact.setEmail(email);
                    existingContact.setSubject(subject);
                    dbManager.updateContact(existingContact);
                    Toast.makeText(requireContext(), "Kontakt ažuriran!", Toast.LENGTH_SHORT).show();
                } else {
                    Contact contact = new Contact(name, email, subject, "prof_default");
                    dbManager.addContact(contact);
                    Toast.makeText(requireContext(), "Kontakt dodan!", Toast.LENGTH_SHORT).show();
                }

                loadContacts();
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    @Override
    public void onSendEmail(Contact contact) {
        if (contact.getEmail() == null || contact.getEmail().isEmpty()) {
            Toast.makeText(requireContext(), "Ovaj kontakt nema email adresu", Toast.LENGTH_SHORT).show();
            return;
        }

        Intent emailIntent = new Intent(Intent.ACTION_SENDTO);
        emailIntent.setData(Uri.parse("mailto:" + contact.getEmail()));
        emailIntent.putExtra(Intent.EXTRA_SUBJECT, "Pitanje - " + contact.getSubject());
        emailIntent.putExtra(Intent.EXTRA_TEXT, "Poštovani " + contact.getName() + ",\n\n");

        if (emailIntent.resolveActivity(requireActivity().getPackageManager()) != null) {
            startActivity(emailIntent);
        } else {
            Toast.makeText(requireContext(), "Nema instalirane email aplikacije", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onEditContact(Contact contact) {
        showAddContactDialog(contact);
    }

    @Override
    public void onDeleteContact(Contact contact) {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.dialog_delete_title))
                .setMessage("Obrisati kontakt \"" + contact.getName() + "\"?")
                .setPositiveButton(getString(R.string.btn_delete), (dialog, which) -> {
                    dbManager.deleteContact(contact.getId());
                    Toast.makeText(requireContext(), "Kontakt obrisan", Toast.LENGTH_SHORT).show();
                    loadContacts();
                })
                .setNegativeButton(getString(R.string.btn_cancel), null)
                .show();
    }
}