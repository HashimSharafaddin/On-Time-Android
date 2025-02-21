package com.examples.ontime.repository.db.tables;


import androidx.annotation.NonNull;
import androidx.room.Entity;

@Entity(tableName = "Lectures", primaryKeys = {"lecCode"})
public class Lectures {


    @NonNull
    String lecCode;

    String lecInstructorId;

    String classId;

    String subjectCode;

    String subjectName;

    String classRoomNo;

    String lecDate;

    String dayName;

    int postFlag = 0;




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

//    public String getClassName() {
//        return className;
//    }
//
//    public void setClassName(String className) {
//        this.className = className;
//    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getClassRoomNo() {
        return classRoomNo;
    }

    public void setClassRoomNo(String classRoomNo) {
        this.classRoomNo = classRoomNo;
    }

    public String getLecDate() {
        return lecDate;
    }

    public void setLecDate(String lecDate) {
        this.lecDate = lecDate;
    }

    public String getDayName() {
        return dayName;
    }

    public void setDayName(String dayName) {
        this.dayName = dayName;
    }

    public int getPostFlag() {
        return postFlag;
    }

    public void setPostFlag(int postFlag) {
        this.postFlag = postFlag;
    }
}
