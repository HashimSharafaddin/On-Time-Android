package com.examples.ontime.repository.db.tables;


import androidx.annotation.NonNull;
import androidx.room.Entity;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "InstructorClasses", primaryKeys = {"classId"})
public class InstructorClasses {

    @SerializedName("classId")
    @NonNull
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

    @SerializedName("sbj_name")
    String subjectName;

    @SerializedName("sbj_code")
    String subjectCode;

    @SerializedName("studentsCount")
    String studentsCount;


    @NonNull
    public String getClassId() {
        return classId;
    }

    public void setClassId(@NonNull String classId) {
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
}
