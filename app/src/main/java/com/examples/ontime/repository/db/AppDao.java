package com.examples.ontime.repository.db;
import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import com.examples.ontime.repository.db.tables.ClassStudents;
import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.repository.db.tables.LectureAttendance;
import com.examples.ontime.repository.db.tables.Lectures;
import com.examples.ontime.repository.db.views.LectureDetailsVU;
import com.examples.ontime.repository.db.views.LectureResultVU;

import java.util.List;

@Dao
public interface AppDao {



    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertInstructorData(Instructor item);

    @Query("SELECT * FROM Instructor")
    LiveData<List<Instructor>> getInstructorData();

    @Query("DELETE FROM Instructor")
    void deleteInstructorData();

////////////////////////////////////////////////////////////////////////////////////


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertClassesList(List<InstructorClasses> itemList);

    @Query("DELETE FROM InstructorClasses")
    void deleteAllClasses();

    @Query("SELECT * FROM InstructorClasses")
    LiveData<List<InstructorClasses>> getClassesItemsList();


    @Query("SELECT * FROM InstructorClasses WHERE  days LIKE :dayName")
    LiveData<List<InstructorClasses>> getTodayClassesItemsList(String dayName);


    @Query("SELECT * FROM InstructorClasses  WHERE classId=:id LIMIT 1")
    LiveData<InstructorClasses> getClassDetails(String id);



    @Query("SELECT * FROM LectureResultVU  WHERE classId=:id ")
    LiveData<List<LectureResultVU>> getLecturesOfClass(String id);



    @Query("SELECT * FROM LectureResultVU  WHERE lecCode=:code ")
    LiveData<LectureResultVU> getResultOfLecture(String code);


    @Query("SELECT * FROM LectureDetailsVU  WHERE lecCode=:code ")
    LiveData<List<LectureDetailsVU>> getStudentsOfLecture(String code);




///////////////////////////////////////////////////////////////////////////////////////////

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStudentsList(List<ClassStudents> itemList);

    @Query("DELETE FROM ClassStudents")
    void deleteAllStudents();

    @Query("SELECT * FROM ClassStudents")
    LiveData<List<ClassStudents>> getStudentsItemsList();


//////////////////////////////////////////////////////////////////////////////////////////////

    @Query("SELECT  Count(distinct subjectCode)  FROM InstructorClasses")
    LiveData<String> getSubjectsCount();



    @Query("SELECT  Count(classId)  FROM InstructorClasses")
    LiveData<String> getClassesCount();


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertNewLecture(Lectures item);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertStudentToLecture(LectureAttendance item);


    @Query("SELECT Count(distinct studentId) FROM LectureAttendance  WHERE lecCode=:code")
    LiveData<String> getTakenAttendanceCount(String code);

    @Query("SELECT Count(distinct lecCode) FROM Lectures  WHERE postFlag = 0")
    LiveData<String> getUnTransferredLecturesCount();

////////////////////////////////////////////////////////////////////////////////////////////////////////



    @Query("SELECT * FROM Lectures  WHERE postFlag=0 ")
    List<Lectures> getUnPostedLectures();


    @Query("SELECT * FROM LectureAttendance  WHERE lecCode=:code")
    List<LectureAttendance> getLectureStudentsByLecCode(String code);


    @Query("UPDATE Lectures set postFlag=1 WHERE postFlag=0")
    void postTransferredLectures();


}
