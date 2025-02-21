package com.examples.ontime.repository.server.model;


import com.google.gson.annotations.SerializedName;

public class StudentClassModel {



    @SerializedName("classId")
    String classId;

    @SerializedName("days")
    String days;

    @SerializedName("fromDate")
    String fromDate;

    @SerializedName("toDate")
    String toDate;

    @SerializedName("fromTime")
    String fromTime;

    @SerializedName("toTime")
    String toTime;

    @SerializedName("classroomNo")
    String classroomNo;

    @SerializedName("sbjName")
    String subjectName;

    @SerializedName("sbjCode")
    String subjectCode;

    @SerializedName("studentsCount")
    String studentsCount;

    @SerializedName("instName")
    String instName;

    @SerializedName("academicNo")
    String academicNo;

    @SerializedName("stdId")
    String stdId;


    public String getClassId() {
        return classId;
    }

    public void setClassId(String classId) {
        this.classId = classId;
    }

    public String getDays() {
        return days;
    }

    public void setDays(String days) {
        this.days = days;
    }

    public String getFromDate() {
        return fromDate;
    }

    public void setFromDate(String fromDate) {
        this.fromDate = fromDate;
    }

    public String getToDate() {
        return toDate;
    }

    public void setToDate(String toDate) {
        this.toDate = toDate;
    }

    public String getFromTime() {

        String formattedTime = fromTime.substring(0, 5); // Extracts "04:30"

        return formattedTime;
//        return fromTime;
    }

    public void setFromTime(String fromTime) {
        this.fromTime = fromTime;
    }

    public String getToTime() {
        return toTime;
    }

    public void setToTime(String toTime) {
        this.toTime = toTime;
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

    public String getStudentsCount() {
        return studentsCount;
    }

    public void setStudentsCount(String studentsCount) {
        this.studentsCount = studentsCount;
    }

    public String getInstName() {
        return instName;
    }

    public void setInstName(String instName) {
        this.instName = instName;
    }

    public String getAcademicNo() {
        return academicNo;
    }

    public void setAcademicNo(String academicNo) {
        this.academicNo = academicNo;
    }

    public String getStdId() {
        return stdId;
    }

    public void setStdId(String stdId) {
        this.stdId = stdId;
    }
}
