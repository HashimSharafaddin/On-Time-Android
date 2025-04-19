package com.examples.ontime.activities.student.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.examples.ontime.activities.base.BaseViewModel;
import com.examples.ontime.repository.server.response.ResponseObject;


public class StudentMainViewModel extends BaseViewModel {


    public StudentMainViewModel(@NonNull Application application) {
        super(application);
    }


    public MutableLiveData<ResponseObject> classesOfStudentListDataMLD = new MutableLiveData<>();


    public MutableLiveData<ResponseObject> classReportListDataMLD = new MutableLiveData<>();


    public MutableLiveData<ResponseObject> sendExcuseResponseMLD = new MutableLiveData<>();




}
