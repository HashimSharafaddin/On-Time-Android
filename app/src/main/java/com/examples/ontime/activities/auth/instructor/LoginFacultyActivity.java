package com.examples.ontime.activities.auth.instructor;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.lifecycle.ViewModelProvider;

import com.examples.ontime.R;
import com.examples.ontime.activities.auth.LoginViewModel;
import com.examples.ontime.activities.base.BaseActivity;
import com.examples.ontime.activities.base.BaseViewModel;
import com.examples.ontime.activities.instructor.main.InstructorMainActivity;
import com.examples.ontime.databinding.ActivityLoginFacultyBinding;
import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.server.consumer.RequestObject;
import com.examples.ontime.repository.server.consumer.WebServiceConnection;
import com.examples.ontime.util.SharedPreferenceHelper;


public class LoginFacultyActivity extends BaseActivity {

    ActivityLoginFacultyBinding binding;
    LoginViewModel viewModel;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginFacultyBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initListeners();
        initObservers();
    }


    @Override
    public BaseViewModel getViewModel() {
        viewModel = new ViewModelProvider(this).get(LoginViewModel.class);
        return viewModel;
    }

    private void initListeners() {
        binding.btnLogin.setOnClickListener(view -> {
            if (binding.edtLoginEmail.getEditText().getText().toString().isEmpty()){
                Toast.makeText(context,"enter email",Toast.LENGTH_SHORT).show();
            }
            if (binding.edtLoginPassword.getEditText().getText().toString().isEmpty()){
                Toast.makeText(context,"enter password",Toast.LENGTH_SHORT).show();
            }
            else  {
                String email = binding.edtLoginEmail.getEditText().getText().toString();
                String pass = binding.edtLoginPassword.getEditText().getText().toString();
                checkLogin(email,pass);
            }
        });
    }


    void checkLogin(String email, String pass){
        ShowProgress(getString(R.string.login), getString(R.string.please_wait),context);
        RequestObject rqstObjectItem = new RequestObject();
        rqstObjectItem.setRequestCode(WebServiceConnection.checkLoginInstructor);
        rqstObjectItem.setEmail(email);
        rqstObjectItem.setPassword(pass);
        viewModel.request(rqstObjectItem, viewModel.instructorDataMLD);
    }



    void initObservers(){
        viewModel.instructorDataMLD.observe(this, responseObject -> {
            HideProgress();
            if (responseObject.getResult().getErrorNumber() == 0 && responseObject.getData()!=null) {
                if (responseObject.getData().getInstructorModel()!=null){ // save instructor data
                    Toast.makeText(context,responseObject.getData().getInstructorModel().getInstructorId(),Toast.LENGTH_SHORT).show();
                    saveInstructor(responseObject.getData().getInstructorModel());
                }
            }
            else {
                String err = responseObject.getResult().getErrorMessage();
                Toast.makeText(context,err,Toast.LENGTH_SHORT).show();
            }
        });
    }



    void saveInstructor(Instructor model){
        viewModel.saveInstructorData(model);

        SharedPreferenceHelper.setSharedPreferenceBoolean(context,SharedPreferenceHelper.isStudentLoggedIn,false);
        SharedPreferenceHelper.setSharedPreferenceBoolean(context,SharedPreferenceHelper.isInstructorLoggedIn,true);

        startActivity(new Intent(getApplicationContext(), InstructorMainActivity.class));
        finish();

        // go next screen
    }




}