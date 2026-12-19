package com.alilab.findit;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.format.DateFormat;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.alilab.findit.data.DatabaseHelper;

public class AddItemActivity extends AppCompatActivity {
    private static final int PICK_IMAGE = 101;
    private TextInputEditText titleInput, descriptionInput, locationInput, dateInput, contactInput;
    private MaterialAutoCompleteTextView typeInput;
    private ImageView preview;
    private Uri selectedImage;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);
        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        locationInput = findViewById(R.id.locationInput);
        dateInput = findViewById(R.id.dateInput);
        contactInput = findViewById(R.id.contactInput);
        typeInput = findViewById(R.id.typeInput);
        preview = findViewById(R.id.imagePreview);

        typeInput.setSimpleItems(new String[]{"Lost", "Found"});
        typeInput.setText("Lost", false);
        dateInput.setText(DateFormat.format("dd MMM yyyy", System.currentTimeMillis()));

        findViewById(R.id.chooseImageButton).setOnClickListener(v -> chooseImage());
        findViewById(R.id.saveItemButton).setOnClickListener(v -> saveItem());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == PICK_IMAGE && resultCode == RESULT_OK && data != null && data.getData() != null) {
            selectedImage = data.getData();
            try {
                getContentResolver().takePersistableUriPermission(selectedImage,
                        Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) { }
            preview.setImageURI(selectedImage);
        }
    }

    private String value(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void saveItem() {
        String title = value(titleInput);
        String location = value(locationInput);
        String contact = value(contactInput);
        if (title.isEmpty() || location.isEmpty() || contact.isEmpty() || typeInput.getText().toString().trim().isEmpty()) {
            Toast.makeText(this, "Please fill title, type, location and contact.", Toast.LENGTH_LONG).show();
            return;
        }
        String image = selectedImage == null ? "" : selectedImage.toString();
        long result = new DatabaseHelper(this).insertItem(title, typeInput.getText().toString(),
                value(descriptionInput), location, value(dateInput), contact, image);
        if (result != -1) {
            Toast.makeText(this, "Item posted successfully!", Toast.LENGTH_SHORT).show();
            finish();
        } else Toast.makeText(this, "Could not save item. Please try again.", Toast.LENGTH_SHORT).show();
    }
}
