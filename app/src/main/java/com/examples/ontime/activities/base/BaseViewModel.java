package com.examples.ontime.activities.base;

import android.app.Application;
import android.content.Context;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.repository.db.views.LectureDetailsVU;
import com.examples.ontime.repository.db.views.LectureResultVU;
import com.examples.ontime.repository.repo.BaseRepository;
import com.examples.ontime.repository.repo.InstructorRepository;
import com.examples.ontime.repository.repo.StudentRepository;
import com.examples.ontime.repository.server.consumer.RequestObject;
import com.examples.ontime.repository.server.response.ResponseObject;

import java.util.List;

/**
 *  on 12/29/2024.
 */
public class BaseViewModel extends AndroidViewModel {


    protected Context context;
    public BaseRepository appRepository;
    public InstructorRepository instructorRepository;
    public StudentRepository studentRepository;


    public BaseViewModel(@NonNull Application application) {
        super(application);
        context = application.getApplicationContext();
        appRepository = BaseRepository.getInstance(application.getApplicationContext());
        instructorRepository = new InstructorRepository(application.getApplicationContext());
        studentRepository = new StudentRepository(application.getApplicationContext());
        appRepository.setWebServiceObject(context);
    }


    public void request(RequestObject requestObject, MutableLiveData<ResponseObject> dataObject) {
        appRepository.getWebServiceObject().Request(requestObject, dataObject);
    }



    public LiveData<List<Instructor>> getInstructorData(){
        return instructorRepository.getInstructorData();
    }



    public LiveData<InstructorClasses> getClassDetails(String id) {
        return instructorRepository.getClassDetails(id);
    }

    public LiveData<List<LectureResultVU>> getLecturesOfClass(String id) {
        return instructorRepository.getLecturesOfClass(id);
    }


    public LiveData<LectureResultVU> getResultOfLecture(String lectureCode) {
        return instructorRepository.getResultOfLecture(lectureCode);
    }

    public LiveData<List<LectureDetailsVU>> getStudentsOfLecture(String code) {
        return instructorRepository.getStudentsOfLecture(code);
    }


}
