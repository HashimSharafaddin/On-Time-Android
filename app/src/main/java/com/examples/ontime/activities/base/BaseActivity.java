package com.examples.ontime.activities.base;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.examples.ontime.repository.db.tables.Instructor;

/**
 *  on 12/29/2024.
 */
public abstract class BaseActivity  extends AppCompatActivity {



    BaseViewModel basicViewModel;


    public Context context;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        context = BaseActivity.this;
//        EventBus.getDefault().register(this);
        basicViewModel = getViewModel();
    }

    public abstract BaseViewModel getViewModel();



    public static ProgressDialog progressDialog;


    public static void ShowProgress(String Title, String Message, Context context) {
        if (progressDialog != null) {
            if (!progressDialog.isShowing()) {
                progressDialog = ProgressDialog.show(context, Title,
                        Message, true);
            }
        } else {
            progressDialog = ProgressDialog.show(context, Title, Message, true);
        }
    }


    public static void HideProgress() {
        if (progressDialog != null) {
            if (progressDialog.isShowing()) {
                progressDialog.dismiss();
            }
        }
    }



    public Instructor instructorData;

    public void getInstructorData(){
        basicViewModel.getInstructorData().observe(this, instructors -> {
            if (instructors!=null&&instructors.size()>0){
                instructorData = instructors.get(0);
            }
        });
    }




    public void makeToast( String toastMessage) {
        Toast.makeText(this, toastMessage, Toast.LENGTH_SHORT).show();
    }



}
