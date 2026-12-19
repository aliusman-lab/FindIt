package com.alilab.findit;

import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.text.format.DateFormat;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.MaterialAutoCompleteTextView;
import com.alilab.findit.data.DatabaseHelper;
import com.alilab.findit.model.Item;
import java.io.File;
import java.io.FileOutputStream;

public class AddItemActivity extends AppCompatActivity {
    private static final int PICK_IMAGE = 101;
    private static final int TAKE_CAMERA = 102;
    private TextInputEditText titleInput, descriptionInput, locationInput, dateInput, contactInput;
    private MaterialAutoCompleteTextView typeInput, categoryInput;
    private ImageView preview;
    private TextView screenTitleText;
    private Uri selectedImage;
    private int editItemId = -1;
    private String existingImageUri = "";

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_item);
        titleInput = findViewById(R.id.titleInput);
        descriptionInput = findViewById(R.id.descriptionInput);
        locationInput = findViewById(R.id.locationInput);
        dateInput = findViewById(R.id.dateInput);
        contactInput = findViewById(R.id.contactInput);
        typeInput = findViewById(R.id.typeInput);
        categoryInput = findViewById(R.id.categoryInput);
        preview = findViewById(R.id.imagePreview);
        screenTitleText = findViewById(R.id.screenTitleText);
        MaterialButton saveButton = findViewById(R.id.saveItemButton);

        typeInput.setSimpleItems(new String[]{"Lost", "Found"});
        typeInput.setText("Lost", false);

        categoryInput.setSimpleItems(new String[]{"Electronics", "Books", "Accessories", "Documents", "Bags", "Others"});
        categoryInput.setText("Electronics", false);

        dateInput.setText(DateFormat.format("dd MMM yyyy", System.currentTimeMillis()));

        editItemId = getIntent().getIntExtra("edit_item_id", -1);
        if (editItemId != -1) {
            screenTitleText.setText("Edit Post");
            saveButton.setText("Update Post");
            loadItemData(editItemId);
        }

        findViewById(R.id.chooseImageButton).setOnClickListener(v -> chooseImage());
        findViewById(R.id.takeCameraBtn).setOnClickListener(v -> takeCameraPhoto());
        saveButton.setOnClickListener(v -> saveItem());
        findViewById(R.id.backButton).setOnClickListener(v -> finish());
    }

    private void loadItemData(int id) {
        Item item = new DatabaseHelper(this).getItem(id);
        if (item != null) {
            titleInput.setText(item.title);
            typeInput.setText(item.type, false);
            categoryInput.setText(item.category, false);
            descriptionInput.setText(item.description);
            locationInput.setText(item.location);
            dateInput.setText(item.date);
            contactInput.setText(item.contact);
            existingImageUri = item.imageUri;
            if (item.imageUri != null && !item.imageUri.isEmpty()) {
                selectedImage = Uri.parse(item.imageUri);
                Glide.with(this).load(selectedImage).placeholder(R.drawable.image_placeholder).into(preview);
            }
        }
    }

    private void chooseImage() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.setType("image/*");
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);
        startActivityForResult(intent, PICK_IMAGE);
    }

    private void takeCameraPhoto() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        startActivityForResult(intent, TAKE_CAMERA);
    }

    @Override protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK) {
            if (requestCode == PICK_IMAGE && data != null && data.getData() != null) {
                selectedImage = data.getData();
                try {
                    getContentResolver().takePersistableUriPermission(selectedImage,
                            Intent.FLAG_GRANT_READ_URI_PERMISSION);
                } catch (SecurityException ignored) { }
                preview.setImageURI(selectedImage);
            } else if (requestCode == TAKE_CAMERA && data != null && data.getExtras() != null) {
                Bitmap bitmap = (Bitmap) data.getExtras().get("data");
                if (bitmap != null) {
                    try {
                        File file = new File(getCacheDir(), "camera_photo_" + System.currentTimeMillis() + ".jpg");
                        FileOutputStream fos = new FileOutputStream(file);
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, fos);
                        fos.close();
                        selectedImage = Uri.fromFile(file);
                        preview.setImageBitmap(bitmap);
                    } catch (Exception e) {
                        Toast.makeText(this, "Failed to capture camera photo.", Toast.LENGTH_SHORT).show();
                    }
                }
            }
        }
    }

    private String value(TextInputEditText input) {
        return input.getText() == null ? "" : input.getText().toString().trim();
    }

    private void saveItem() {
        String title = value(titleInput);
        String location = value(locationInput);
        String contact = value(contactInput);
        String type = typeInput.getText().toString().trim();
        String category = categoryInput.getText().toString().trim();

        if (title.isEmpty() || location.isEmpty() || contact.isEmpty() || type.isEmpty() || category.isEmpty()) {
            Toast.makeText(this, "Please fill title, type, category, location and contact.", Toast.LENGTH_LONG).show();
            return;
        }

        String image = selectedImage != null ? selectedImage.toString() : existingImageUri;
        DatabaseHelper db = new DatabaseHelper(this);

        if (editItemId != -1) {
            int rows = db.updateItem(editItemId, title, type, category, value(descriptionInput),
                    location, value(dateInput), contact, image);
            if (rows > 0) {
                Toast.makeText(this, "Post updated successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Could not update post. Please try again.", Toast.LENGTH_SHORT).show();
            }
        } else {
            long result = db.insertItem(title, type, category, value(descriptionInput),
                    location, value(dateInput), contact, image, true);
            if (result != -1) {
                Toast.makeText(this, "Item posted successfully!", Toast.LENGTH_SHORT).show();
                finish();
            } else {
                Toast.makeText(this, "Could not save item. Please try again.", Toast.LENGTH_SHORT).show();
            }
        }
    }
}
