package com.examples.ontime.repository.db;
import android.content.Context;
import android.database.sqlite.SQLiteCantOpenDatabaseException;
import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import com.examples.ontime.repository.db.tables.ClassStudents;
import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.repository.db.tables.LectureAttendance;
import com.examples.ontime.repository.db.tables.Lectures;
import com.examples.ontime.repository.db.views.LectureDetailsVU;
import com.examples.ontime.repository.db.views.LectureResultVU;


@Database(entities = {
        Instructor.class,
        InstructorClasses.class,
        ClassStudents.class,
        Lectures.class,
        LectureAttendance.class},

        views = {LectureResultVU.class, LectureDetailsVU.class},

        version = 1 ,
        exportSchema = false)

public abstract class DatabaseCreator extends RoomDatabase {

    private static volatile DatabaseCreator instance;

    public abstract AppDao appDao();


    private static final Object LOCK = new Object();


    public static DatabaseCreator getInstance(Context context) {
        try {
            if (instance == null) {
                synchronized (LOCK) {
                    if (instance == null) {
                        instance = Room.databaseBuilder(
                                context.getApplicationContext(), DatabaseCreator.class, "smart_attendance_db")
                                .fallbackToDestructiveMigration()
                                .allowMainThreadQueries()
                                .build();
                    }
                }
            }
        }
        catch (SQLiteCantOpenDatabaseException e) {
            e.printStackTrace();
        }
        return instance;
    }


}


//SELECT
//        s.studentId,
//        s.studentAcademicNo,
//        s.studentName,
//        l.lecCode,
//        l.lecDate,
//        c.subjectCode,
//        c.classroomNo,
//        c.subjectName,
//
//        CASE   WHEN la.studentId IS NOT NULL THEN '1'   ELSE '0'  END AS attendance_status
//        FROM     ClassStudents s
//        JOIN     InstructorClasses c ON s.classId = c.classId
//        JOIN     Lectures l ON c.classId = l.classId
//        LEFT JOIN    LectureAttendance la ON s.studentId = la.studentId AND l.lecCode = la.lecCode;


//    SELECT l.* ,
//        (SELECT COUNT(lecCode) from lectureattendance where lecCode = l.lecCode) as attended,
//        (SELECT studentsCount from InstructorClasses where classId = l.classId) as studentsCount
//        From Lectures l