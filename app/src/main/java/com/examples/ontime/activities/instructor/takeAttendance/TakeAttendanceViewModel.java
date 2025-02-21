package com.examples.ontime.activities.instructor.takeAttendance;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;

import com.examples.ontime.activities.base.BaseViewModel;
import com.examples.ontime.repository.db.tables.LectureAttendance;
import com.examples.ontime.repository.db.tables.Lectures;

/**
 *  on 12/29/2024.
 */
public class TakeAttendanceViewModel extends BaseViewModel {


    public TakeAttendanceViewModel(@NonNull Application application) {
        super(application);
    }




    public void insertNewLecture(Lectures lectures) {
        instructorRepository.insertNewLecture(lectures);
    }

    public void insertStudentToLecture(LectureAttendance item) {
        instructorRepository.insertStudentToLecture(item);
    }

    public LiveData<String> getTakenAttendanceCount(String lectureCode) {
        return instructorRepository.getTakenAttendanceCount(lectureCode);
    }





}
