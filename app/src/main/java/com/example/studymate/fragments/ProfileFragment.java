package com.example.studymate.fragments;

import android.app.AlertDialog;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.fragment.app.Fragment;

import com.example.studymate.R;
import com.example.studymate.database.DatabaseManager;
import com.example.studymate.models.User;
import com.example.studymate.utils.SharedPrefManager;
import com.example.studymate.utils.ValidationUtils;

public class ProfileFragment extends Fragment {

    private ImageView imgProfile;
    private TextView tvName, tvEmail, tvStatsSubjects, tvStatsTasks, tvStatsGrades;
    private Button btnEditName, btnChangePhoto, btnLogout;

    private DatabaseManager dbManager;
    private SharedPrefManager prefs;

    private final ActivityResultLauncher<Intent> galleryLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getData() != null) {
                    Uri imageUri = result.getData().getData();
                    if (imageUri != null) {
                        imgProfile.setImageURI(imageUri);
                        saveProfileImage(imageUri.toString());
                    }
                }
            });

    private final ActivityResultLauncher<Intent> cameraLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getData() != null && result.getData().getExtras() != null) {
                    android.graphics.Bitmap photo =
                            (android.graphics.Bitmap) result.getData().getExtras().get("data");
                    if (photo != null) {
                        imgProfile.setImageBitmap(photo);
                        Toast.makeText(requireContext(), "Slika ažurirana!", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    public ProfileFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        dbManager = new DatabaseManager(requireContext());
        prefs = SharedPrefManager.getInstance(requireContext());

        initViews(view);
        loadProfileData();
        setListeners();

        return view;
    }

    private void initViews(View view) {
        imgProfile = view.findViewById(R.id.imgProfile);
        tvName = view.findViewById(R.id.tvProfileName);
        tvEmail = view.findViewById(R.id.tvProfileEmail);
        tvStatsSubjects = view.findViewById(R.id.tvStatsSubjects);
        tvStatsTasks = view.findViewById(R.id.tvStatsTasks);
        tvStatsGrades = view.findViewById(R.id.tvStatsGrades);
        btnEditName = view.findViewById(R.id.btnEditName);
        btnChangePhoto = view.findViewById(R.id.btnChangePhoto);
        btnLogout = view.findViewById(R.id.btnLogout);
    }

    private void loadProfileData() {
        tvName.setText(prefs.getUserName());
        tvEmail.setText(prefs.getUserEmail());

        User user = dbManager.getUserById(prefs.getUserId());
        if (user != null && user.getProfileImage() != null && !user.getProfileImage().isEmpty()) {
            try {
                imgProfile.setImageURI(Uri.parse(user.getProfileImage()));
            } catch (Exception e) {
                imgProfile.setImageResource(R.mipmap.ic_launcher_round);
            }
        }

        tvStatsSubjects.setText(String.valueOf(dbManager.getAllSubjects().size()));
        tvStatsTasks.setText(String.valueOf(dbManager.getPendingTasks().size()));
        tvStatsGrades.setText(String.valueOf(dbManager.getAllGrades().size()));
    }

    private void setListeners() {
        btnEditName.setOnClickListener(v -> showEditNameDialog());
        btnChangePhoto.setOnClickListener(v -> showPhotoOptions());
        btnLogout.setOnClickListener(v -> showLogoutDialog());
    }

    private void showEditNameDialog() {
        View dialogView = LayoutInflater.from(requireContext())
                .inflate(R.layout.dialog_edit_name, null);

        EditText etName = dialogView.findViewById(R.id.etNewName);
        etName.setText(prefs.getUserName());
        etName.setSelection(etName.getText().length());

        AlertDialog dialog = new AlertDialog.Builder(requireContext())
                .setTitle("Promijeni ime")
                .setView(dialogView)
                .setPositiveButton("Sačuvaj", null)
                .setNegativeButton("Otkaži", null)
                .create();

        dialog.setOnShowListener(d -> {
            Button btnSave = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            btnSave.setOnClickListener(v -> {
                String newName = etName.getText().toString().trim();
                if (ValidationUtils.isEmpty(newName)) {
                    etName.setError("Ime ne može biti prazno");
                    return;
                }
                User user = dbManager.getUserById(prefs.getUserId());
                if (user != null) {
                    user.setName(newName);
                    dbManager.updateUser(user);
                    prefs.saveLoginSession(user.getId(), newName, user.getEmail());
                    tvName.setText(newName);
                    Toast.makeText(requireContext(), "Ime ažurirano!", Toast.LENGTH_SHORT).show();
                }
                dialog.dismiss();
            });
        });

        dialog.show();
    }

    private void showPhotoOptions() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Promijeni profilnu sliku")
                .setItems(new String[]{"Galerija", "Kamera"}, (dialog, which) -> {
                    if (which == 0) openGallery();
                    else openCamera();
                })
                .setNegativeButton("Otkaži", null)
                .show();
    }

    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        galleryLauncher.launch(intent);
    }

    private void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        cameraLauncher.launch(intent);
    }

    private void saveProfileImage(String imageUri) {
        User user = dbManager.getUserById(prefs.getUserId());
        if (user != null) {
            user.setProfileImage(imageUri);
            dbManager.updateUser(user);
            Toast.makeText(requireContext(), "Slika ažurirana!", Toast.LENGTH_SHORT).show();
        }
    }

    private void showLogoutDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(getString(R.string.dialog_logout_title))
                .setMessage(getString(R.string.dialog_logout_message))
                .setPositiveButton("Da", (dialog, which) -> {
                    prefs.logout();
                    Intent intent = new Intent(requireActivity(),
                            com.example.studymate.activities.LoginActivity.class);
                    intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                    startActivity(intent);
                    requireActivity().finish();
                })
                .setNegativeButton("Ne", null)
                .show();
    }
}