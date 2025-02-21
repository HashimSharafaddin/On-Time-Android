package com.examples.ontime.activities.auth;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.examples.ontime.activities.base.BaseViewModel;
import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.server.response.ResponseObject;

/**
 *  on 12/29/2024.
 */
public class LoginViewModel extends BaseViewModel {


    public LoginViewModel(@NonNull Application application) {
        super(application);
    }



    public MutableLiveData<ResponseObject> studentDataMLD = new MutableLiveData<>();

    public MutableLiveData<ResponseObject> instructorDataMLD = new MutableLiveData<>();


    public void saveInstructorData(Instructor instructor) {
        instructorRepository.saveInstructorData(instructor);

    }





}
