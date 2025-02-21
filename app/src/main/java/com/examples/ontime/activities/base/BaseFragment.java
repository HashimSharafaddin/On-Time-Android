package com.examples.ontime.activities.base;

import android.app.ProgressDialog;
import android.content.Context;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.fragment.app.Fragment;

import com.examples.ontime.repository.db.tables.Instructor;


public abstract class BaseFragment extends Fragment {



    BaseViewModel basicViewModel;




    @Override
    public void onAttach(@NonNull Context context) {
        super.onAttach(context);
        // This makes sure that the container activity has implemented



    }




    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        basicViewModel  = getViewModel();
        setHasOptionsMenu(true);
//        initInterface(this);
    }


    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

        return super.onCreateView(inflater, container, savedInstanceState);
    }

    public abstract BaseViewModel getViewModel();

    public void initToolbar(String title,Toolbar toolbar) {

        ((AppCompatActivity) getActivity()).setSupportActionBar(toolbar);
        ((AppCompatActivity) getActivity()). getSupportActionBar().setDisplayUseLogoEnabled(false);
        ((AppCompatActivity) getActivity()).getSupportActionBar().setDisplayShowTitleEnabled(true);
//        ((AppCompatActivity) getActivity()). getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        ((AppCompatActivity) getActivity()). getSupportActionBar().setDisplayShowHomeEnabled(true);
        ((AppCompatActivity) getActivity()). getSupportActionBar().setTitle(title);

    }



//////////////////////////////////////////////////////////////////////////////////////////////////
public static ProgressDialog progressDialog;

    public static void ShowProgress(String Title, String Message, Context context) {
    try {
        if (progressDialog != null) {
            if (!progressDialog.isShowing()) {
                progressDialog = ProgressDialog.show(context, Title,
                        Message, true);
            }
        } else {
            progressDialog = ProgressDialog.show(context, Title,
                    Message, true);
        }
    } catch (Exception Ignored) {
    }

}

    public static void HideProgress() {
        try {
            if (progressDialog != null) {
                if (progressDialog.isShowing()) {
                    progressDialog.dismiss();
                }
            }
        } catch (Exception Ignored) {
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






}



