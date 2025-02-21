package com.examples.ontime.repository.db.tables;

import androidx.annotation.NonNull;
import androidx.room.Entity;


@Entity(tableName = "LectureAttendance", primaryKeys = {"lecCode","classId","studentId"})
public class LectureAttendance {


    @NonNull
    String lecCode;

    String lecInstructorId;

    @NonNull
    String classId;

    @NonNull
    String studentId;

    String studentAcademicNo;

    String date;


    public String getLecCode() {
        return lecCode;
    }

    public void setLecCode(String lecCode) {
        this.lecCode = lecCode;
    }

    public String getLecInstructorId() {
        return lecInstructorId;
    }

    public void setLecInstructorId(String lecInstructorId) {
        this.lecInstructorId = lecInstructorId;
    }

    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getStudentAcademicNo() {
        return studentAcademicNo;
    }

    public void setStudentAcademicNo(String studentAcademicNo) {
        this.studentAcademicNo = studentAcademicNo;
    }


    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

}
