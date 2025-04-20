package com.examples.ontime.activities.student.excuse;
import static com.examples.ontime.repository.server.consumer.WebServiceConnection.addExcuse;

import android.Manifest;
import android.app.AlertDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.util.Log;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import androidx.lifecycle.ViewModelProvider;

import com.examples.ontime.R;
import com.examples.ontime.activities.base.BaseActivity;
import com.examples.ontime.activities.student.main.StudentMainViewModel;
import com.examples.ontime.databinding.ActivityAddExcuseBinding;
import com.examples.ontime.repository.server.consumer.RequestObject;
import com.examples.ontime.repository.server.request.ExcuseRequest;
import com.examples.ontime.util.SharedPreferenceHelper;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Objects;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;


public class AddExcuseActivity extends BaseActivity {

    StudentMainViewModel mViewModel;

    ActivityAddExcuseBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAddExcuseBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        DefineToolbar(getString(R.string.add_excuse));
        initListeners();
        observeData();
    }

    @Override
    public StudentMainViewModel getViewModel() {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(StudentMainViewModel.class);
        return mViewModel;
    }


    public void DefineToolbar(String Title) {
        setSupportActionBar(binding.toolbar);
        getSupportActionBar().setDisplayUseLogoEnabled(false);
        getSupportActionBar().setDisplayShowTitleEnabled(true);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowHomeEnabled(true);
        getSupportActionBar().setTitle(Title);
        binding.toolbar.setNavigationOnClickListener(view -> finish());
    }

    void  initListeners(){
        binding.btnAddImage.setOnClickListener(view -> {
            ShowMediaDialog();
        });


        binding.btnSave.setOnClickListener(view -> {
            if (Objects.requireNonNull(binding.edExTitle.getEditText()).getText().toString().isEmpty()){
                Toast.makeText(context, "Enter the reason please", Toast.LENGTH_SHORT).show();
                return;
            }
           else if (Objects.requireNonNull(binding.edExDesc.getEditText()).getText().toString().isEmpty()){
                Toast.makeText(context, "Enter the Description please", Toast.LENGTH_SHORT).show();
                return;
            }

            if (imageUri==null){
                Toast.makeText(context, "Attach image please", Toast.LENGTH_SHORT).show();
            return;
            }

            sendDataToServer();
        });
    }


    Uri imageUri = null; // The Uri of your image file


    void sendDataToServer(){

        String studentId = SharedPreferenceHelper.getSharedPreferenceString(this, SharedPreferenceHelper.studentID,"");

        String title = Objects.requireNonNull(binding.edExTitle.getEditText()).getText().toString();
        String body = Objects.requireNonNull(binding.edExDesc.getEditText()).getText().toString();

        RequestBody studentIdBody = RequestBody.create(MediaType.parse("text/plain"), studentId);
        RequestBody classIdBody = RequestBody.create(MediaType.parse("text/plain"), getIntent().getStringExtra("c_id"));
        RequestBody lecIdBody = RequestBody.create(MediaType.parse("text/plain"), getIntent().getStringExtra("lec_code"));
        RequestBody lecCodeBody = RequestBody.create(MediaType.parse("text/plain"), getIntent().getStringExtra("lec_code"));
        RequestBody titleBody = RequestBody.create(MediaType.parse("text/plain"), title);
        RequestBody bodyBody = RequestBody.create(MediaType.parse("text/plain"), body);

        File imageFile = copyUriToFile(imageUri);


        RequestBody requestFile = RequestBody.create(MediaType.parse("image/*"), imageFile);
        MultipartBody.Part photoPart = MultipartBody.Part.createFormData("photo", imageFile.getName(), requestFile);

        ExcuseRequest request = new ExcuseRequest(studentIdBody, classIdBody, lecIdBody , lecCodeBody , titleBody , bodyBody, photoPart);

        RequestObject requestObject = new RequestObject();
        requestObject.setExcuseRequest(request);
        requestObject.setRequestCode(addExcuse);
        requestObject.setStudentID(studentId);

        ShowProgress(getString(R.string.add_excuse),getString(R.string.please_wait), context);
        mViewModel.request(requestObject, mViewModel.sendExcuseResponseMLD);

    }

    void observeData(){
        mViewModel.sendExcuseResponseMLD.observe(this, responseObject -> {
            HideProgress();

            if (responseObject.getResult().getErrorNumber()==0){
                Toast.makeText(context, "Success", Toast.LENGTH_SHORT).show();
                finish();
            }
            else  {
                Toast.makeText(context, responseObject.getResult().getErrorMessage(), Toast.LENGTH_SHORT).show();
            }

        });
    }




    private void ShowMediaDialog() {

        final CharSequence[] items = {context.getString(R.string.take_photo), context.getString(R.string.choose_gallery_photo)};
        AlertDialog.Builder builder = new AlertDialog.Builder(context);
        builder.setTitle(getString(R.string.attach_img));
        builder.setItems(items, (dialog, item) -> {
            switch (item) {
                case 0:
                    if (ContextCompat.checkSelfPermission(AddExcuseActivity.this, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
                        ActivityCompat.requestPermissions(AddExcuseActivity.this, new String[]{Manifest.permission.CAMERA}, 32);
                    } else {
                        openCamera();
                    }
                    break;
                case 1:
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {

                        if (ContextCompat.checkSelfPermission(AddExcuseActivity.this, Manifest.permission.READ_MEDIA_IMAGES) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(AddExcuseActivity.this, new String[]{Manifest.permission.READ_MEDIA_IMAGES}, 32);
                        } else {
                            openGallery();
                        }

                    } else {

                        if (ContextCompat.checkSelfPermission(AddExcuseActivity.this, Manifest.permission.READ_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED) {
                            ActivityCompat.requestPermissions(AddExcuseActivity.this, new String[]{Manifest.permission.READ_EXTERNAL_STORAGE}, 32);
                        } else {
                            openGallery();
                        }
                    }
                    break;
            }
        });
        builder.show();
    }


    void  setImage(Bitmap bitmap ){
        binding.ivExImg.setImageBitmap(bitmap);
    }


    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode == RESULT_OK) {

            if (requestCode == 1) {
                if (photoFile != null && photoFile.exists()) {
                    Bitmap bitmap = BitmapFactory.decodeFile(photoFile.getAbsolutePath());
                    setImage(bitmap); // Preview in ImageView
                    imageUri = Uri.fromFile(photoFile); // Save for upload
                    Log.d("CAMERA", "Photo path: " + photoFile.getAbsolutePath());
                } else {
                    Log.e("CAMERA", "Photo file not found");
                }
            }

            else if (requestCode == 2 && data != null) {
                Uri selectedImage = data.getData();
                try {
                    Bitmap bitmap = MediaStore.Images.Media.getBitmap(this.getContentResolver(), selectedImage);
                    setImage(bitmap);
                    imageUri = selectedImage; // still useful if needed elsewhere

                    // ✅ Copy to real file you can upload
                    File copiedFile = copyUriToFile(selectedImage);
                    if (copiedFile != null) {
                        Log.d("GALLERY", "Copied file path: " + copiedFile.getAbsolutePath());
                        // Use copiedFile for Retrofit upload
                    } else {
                        Log.e("GALLERY", "Failed to copy image to file");
                    }

                } catch (IOException e) {
                    e.printStackTrace();
                }
            }

        }
    }


    private File    createImageFile() throws IOException {
        String timeStamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String imageFileName = "JPEG_" + timeStamp + "_";
        File storageDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
        return File.createTempFile(imageFileName, ".jpg", storageDir);
    }


    private File photoFile;
    private void openCamera() {
        Intent cameraIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (cameraIntent.resolveActivity(getPackageManager()) != null) {
            try {
                photoFile = createImageFile();
            } catch (IOException ex) {
                ex.printStackTrace();
            }

            if (photoFile != null) {
                imageUri = FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".fileprovider", // from provider authority
                        photoFile
                );
                cameraIntent.putExtra(MediaStore.EXTRA_OUTPUT, imageUri);
                startActivityForResult(cameraIntent, 1);
            }
        }
    }



    private void openGallery() {
        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        intent.setType("image/*");
        startActivityForResult(Intent.createChooser(intent, "Select Picture"), 2);
    }


    public File copyUriToFile(Uri uri) {
        File file = null;
        try {
            InputStream inputStream = getContentResolver().openInputStream(uri);
            if (inputStream != null) {
                String fileName = "IMG_" + System.currentTimeMillis() + ".jpg";
                File outputDir = getExternalFilesDir(Environment.DIRECTORY_PICTURES);
                file = new File(outputDir, fileName);
                OutputStream outputStream = new FileOutputStream(file);

                byte[] buffer = new byte[4096];
                int read;
                while ((read = inputStream.read(buffer)) != -1) {
                    outputStream.write(buffer, 0, read);
                }
                outputStream.flush();
                inputStream.close();
                outputStream.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        return file;
    }


}