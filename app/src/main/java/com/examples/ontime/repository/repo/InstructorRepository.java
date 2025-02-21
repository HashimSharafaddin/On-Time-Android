package com.examples.ontime.repository.repo;

import android.content.Context;

import androidx.lifecycle.LiveData;

import com.examples.ontime.repository.db.tables.ClassStudents;
import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.repository.db.tables.LectureAttendance;
import com.examples.ontime.repository.db.tables.Lectures;
import com.examples.ontime.repository.db.views.LectureDetailsVU;
import com.examples.ontime.repository.db.views.LectureResultVU;
import com.examples.ontime.repository.server.model.LecturePost;
import com.examples.ontime.repository.server.request.TransferRequest;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;


public class InstructorRepository extends BaseRepository{

    public InstructorRepository(Context context) {
        super(context);
    }





    public void saveInstructorData(Instructor instructor) {
        executor.execute(() -> {
            mDb.appDao().deleteInstructorData();
            mDb.appDao().insertInstructorData(instructor);
        });
    }



    public void deleteInstructorData() {
        executor.execute(() -> {
            mDb.appDao().deleteInstructorData();
        });
    }



    public LiveData<List<Instructor>> getInstructorData(){
        return mDb.appDao().getInstructorData();
    }


////////////////////////////////////////////////////////////////////////
    public void saveClassesList(List<InstructorClasses>  classesList) {
        executor.execute(() -> {
            mDb.appDao().deleteAllClasses();
            if (classesList!=null && !classesList.isEmpty()){
                mDb.appDao().insertClassesList(classesList);
            }
        });
    }

    public LiveData<List<InstructorClasses>> getClassesList() {
        return mDb.appDao().getClassesItemsList();
    }


    public LiveData<List<InstructorClasses>> getTodayClassesItemsList(String dayName) {
        String newDay = "%"+dayName+"%";
        return mDb.appDao().getTodayClassesItemsList(newDay);
    }


    public LiveData<InstructorClasses> getClassDetails(String id) {
        return mDb.appDao().getClassDetails(id);
    }


    public LiveData<List<LectureResultVU>> getLecturesOfClass(String id) {
        return mDb.appDao().getLecturesOfClass(id);
    }


    public LiveData<List<LectureDetailsVU>> getStudentsOfLecture(String code) {
        return mDb.appDao().getStudentsOfLecture(code);
    }


    public LiveData<LectureResultVU> getResultOfLecture(String code) {
        return mDb.appDao().getResultOfLecture(code);
    }



    public void saveStudentsList(List<ClassStudents>  studentsList) {
        executor.execute(() -> {
            mDb.appDao().deleteAllStudents();
            if (studentsList!=null && !studentsList.isEmpty()){
                mDb.appDao().insertStudentsList(studentsList);
            }
        });
    }

    public LiveData<List<ClassStudents>> getStudentsList() {
        return mDb.appDao().getStudentsItemsList();
    }


////////////////////////////////////////////////////////////////////////////////////


    public void insertNewLecture(Lectures lectures) {
        mDb.appDao().insertNewLecture(lectures);
    }


    public void insertStudentToLecture(LectureAttendance item) {
        mDb.appDao().insertStudentToLecture(item);
    }


    public LiveData<String> getTakenAttendanceCount(String lectureCode) { return mDb.appDao().getTakenAttendanceCount(lectureCode);}


///////////////////////////////////////////////////////////////////////////////////////




    public LiveData<String> getClassesCount() { return mDb.appDao().getClassesCount();}
    public LiveData<String> getSubjectsCount() {
        return mDb.appDao().getSubjectsCount();
    }

    public LiveData<String> getUnTransferredLecturesCount() {
        return mDb.appDao().getUnTransferredLecturesCount();
    }


//////////////////////////////////////////////////////////////////////////////////////////////





    public TransferRequest getLectureTransferPost() {

        TransferRequest postRequstObject = new TransferRequest();

        try {
            mDb.runInTransaction((Callable<Object>) () -> {
                List<LecturePost> lecturePostList = new ArrayList<>();

                List<Lectures> lecturesList = mDb.appDao().getUnPostedLectures();

                if (lecturesList != null && lecturesList.size() > 0) {
                    for (int i = 0; i < lecturesList.size(); i++) {
                        Lectures lectureItem = lecturesList.get(i);

                        final LecturePost lecturePost = new LecturePost();
                        lecturePost.setLecture(lectureItem);

                        List<LectureAttendance> attendanceList = mDb.appDao().getLectureStudentsByLecCode(lectureItem.getLecCode());

//                        if (attendanceList != null && attendanceList.size() > 0) {
                            lecturePost.setLectureAttendanceList(attendanceList);
//                        }

                        lecturePostList.add(lecturePost);

                    }
                    postRequstObject.setLecturePost(lecturePostList);

                }
                return true;
            });
        } catch (Exception e) {
            //on failure
        }

        return postRequstObject;
    }



    public void postTransferredLectures() {
        mDb.appDao().postTransferredLectures();
    }


}
