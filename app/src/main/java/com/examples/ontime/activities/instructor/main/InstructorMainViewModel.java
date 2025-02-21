package com.examples.ontime.activities.instructor.main;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.examples.ontime.activities.base.BaseViewModel;
import com.examples.ontime.repository.db.tables.ClassStudents;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.repository.server.request.TransferRequest;
import com.examples.ontime.repository.server.response.ResponseObject;

import java.util.List;

/**
 *  on 12/29/2024.
 */
public class InstructorMainViewModel extends BaseViewModel {


    public InstructorMainViewModel(@NonNull Application application) {
        super(application);
    }



    public MutableLiveData<ResponseObject> classesListDataMLD = new MutableLiveData<>();

    public MutableLiveData<ResponseObject> transferDataResponseMLD = new MutableLiveData<>();



    public void saveClassesList(List<InstructorClasses> classes) {
        instructorRepository.saveClassesList(classes);
    }


    public LiveData<List<InstructorClasses>> getUpdatesClassesList() {
        return instructorRepository.getClassesList();
    }


    public LiveData<List<InstructorClasses>> getInstructorClassesList(String dayName) {
        if (dayName.isEmpty())
            return instructorRepository.getClassesList();
        else
            return instructorRepository.getTodayClassesItemsList(dayName);
    }

//////////////////////////////////////////////////////////////////////////

    public void saveStudentsList(List<ClassStudents> students) {
        instructorRepository.saveStudentsList(students);
    }


    public LiveData<List<ClassStudents>> getUpdatesStudentsList() {
        return instructorRepository.getStudentsList();
    }





/////////////////////////////////////////////////////////////////////////////




    public LiveData<String> getClassesCount() {
        return instructorRepository.getClassesCount();
    }


    public LiveData<String> getSubjectsCount() {
        return instructorRepository.getSubjectsCount();
    }


    public LiveData<String> getUnTransferredLecturesCount() {
        return instructorRepository.getUnTransferredLecturesCount();
    }




    public void deleteInstructorData() {
        instructorRepository.deleteInstructorData();
    }




    public TransferRequest getLectureTransferPost() {
       return instructorRepository.getLectureTransferPost();
    }

    public void postTransferredLectures() {
        instructorRepository.postTransferredLectures();
    }




}
