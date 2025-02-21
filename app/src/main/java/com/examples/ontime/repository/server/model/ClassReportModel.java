package com.examples.ontime.repository.server.model;


import com.google.gson.annotations.SerializedName;

public class ClassReportModel {



    @SerializedName("lecCode")
    String lecCode;

    @SerializedName("lecDate")
    String lecDate;

//    @SerializedName("classroom")
//    String classroom;

//    @SerializedName("sbjCode")
//    String sbjCode;
//
//    @SerializedName("sbjName")
//    String sbjName;

    @SerializedName("studentId")
    String studentId;

    @SerializedName("classroomNo")
    String classroomNo;

    @SerializedName("sbjName")
    String subjectName;

    @SerializedName("sbjCode")
    String subjectCode;


    @SerializedName("present_flag")
    String present_flag;

    @SerializedName("academicNo")
    String academicNo;

    @SerializedName("studentName")
    String studentName;


    public String getLecCode() {
        return lecCode;
    }

    public void setLecCode(String lecCode) {
        this.lecCode = lecCode;
    }

    public String getLecDate() {
        String [] resultDate = lecDate.split(" ");


        return resultDate[0];
//        return lecDate;
    }

    public void setLecDate(String lecDate) {
        this.lecDate = lecDate;
    }

//    public String getClassroom() {
//        return classroom;
//    }
//
//    public void setClassroom(String classroom) {
//        this.classroom = classroom;
//    }

//    public String getSbjCode() {
//        return sbjCode;
//    }
//
//    public void setSbjCode(String sbjCode) {
//        this.sbjCode = sbjCode;
//    }
//
//    public String getSbjName() {
//        return sbjName;
//    }
//
//    public void setSbjName(String sbjName) {
//        this.sbjName = sbjName;
//    }

    public String getStudentId() {
        return studentId;
    }

    public void setStudentId(String studentId) {
        this.studentId = studentId;
    }

    public String getClassroomNo() {
        return classroomNo;
    }

    public void setClassroomNo(String classroomNo) {
        this.classroomNo = classroomNo;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public String getSubjectCode() {
        return subjectCode;
    }

    public void setSubjectCode(String subjectCode) {
        this.subjectCode = subjectCode;
    }


    public String getPresent_flag() {
        return present_flag;
    }

    public void setPresent_flag(String present_flag) {
        this.present_flag = present_flag;
    }

    public String getAcademicNo() {
        return academicNo;
    }

    public void setAcademicNo(String academicNo) {
        this.academicNo = academicNo;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }
}
