package com.examples.ontime.repository.db.tables;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "ClassStudents")
public class ClassStudents {


    @PrimaryKey(autoGenerate = true)
    int id;
    @SerializedName("classId")
    String classId;
    @SerializedName("studentId")
    String studentId;

    @SerializedName("studentName")
    String studentName;

    @SerializedName("studentAcademicNo")
    String studentAcademicNo;

    @SerializedName("classroomNo")
    String classroomNo;

    @SerializedName("sbjName")
    String sbjName;

    @SerializedName("sbjCode")
    String sbjCode;


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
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

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getStudentAcademicNo() {
        return studentAcademicNo;
    }

    public void setStudentAcademicNo(String studentAcademicNo) {
        this.studentAcademicNo = studentAcademicNo;
    }

    public String getClassroomNo() {
        return classroomNo;
    }

    public void setClassroomNo(String classroomNo) {
        this.classroomNo = classroomNo;
    }

    public String getSbjName() {
        return sbjName;
    }

    public void setSbjName(String sbjName) {
        this.sbjName = sbjName;
    }

    public String getSbjCode() {
        return sbjCode;
    }

    public void setSbjCode(String sbjCode) {
        this.sbjCode = sbjCode;
    }
}
