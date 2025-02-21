package com.examples.ontime.activities.auth.student;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.lifecycle.ViewModelProvider;

import com.examples.ontime.R;
import com.examples.ontime.activities.auth.LoginViewModel;
import com.examples.ontime.activities.base.BaseActivity;
import com.examples.ontime.activities.base.BaseViewModel;
import com.examples.ontime.activities.student.main.StudentMainActivity;
import com.examples.ontime.databinding.ActivityLoginStudentBinding;
import com.examples.ontime.repository.server.consumer.RequestObject;
import com.examples.ontime.repository.server.consumer.WebServiceConnection;
import com.examples.ontime.repository.server.model.StudentModel;
import com.examples.ontime.util.SharedPreferenceHelper;


public class LoginStudentActivity extends BaseActivity {
    ActivityLoginStudentBinding binding;
    LoginViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginStudentBinding.inflate(getLayoutInflater());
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
        binding.btnLogin.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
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
            }
        });

    }




    void checkLogin(String email, String pass){
        ShowProgress(getString(R.string.login),getString(R.string.please_wait),context);
        RequestObject rqstObjectItem = new RequestObject();
        rqstObjectItem.setRequestCode(WebServiceConnection.checkLoginStudent);
        rqstObjectItem.setEmail(email);
        rqstObjectItem.setPassword(pass);
        viewModel.request(rqstObjectItem, viewModel.studentDataMLD);
    }



    void initObservers(){
        viewModel.studentDataMLD.observe(this, responseObject -> {

            HideProgress();
             if (responseObject.getResult().getErrorNumber() == 0 && responseObject.getData()!=null) {
                    if (responseObject.getData().getStudentModel()!=null){ // save student data
                        saveStudent(responseObject.getData().getStudentModel());
                    }
             }

             else {
                    String err = responseObject.getResult().getErrorMessage();
                    Toast.makeText(context,err,Toast.LENGTH_SHORT).show();
             }
        });
    }



    void saveStudent(StudentModel model){

        SharedPreferenceHelper.setSharedPreferenceString(context,SharedPreferenceHelper.studentName,model.getName());
        SharedPreferenceHelper.setSharedPreferenceString(context,SharedPreferenceHelper.studentAcademicNo,model.getAcademic_no());
        SharedPreferenceHelper.setSharedPreferenceString(context,SharedPreferenceHelper.studentID,model.getId());

        SharedPreferenceHelper.setSharedPreferenceBoolean(context,SharedPreferenceHelper.isStudentLoggedIn,true);
        SharedPreferenceHelper.setSharedPreferenceBoolean(context,SharedPreferenceHelper.isInstructorLoggedIn,false);

        // go next screen
        startActivity(new Intent(getApplicationContext(), StudentMainActivity.class));

        finish();
    }




}
