package com.examples.ontime.repository.db.views;


import androidx.room.DatabaseView;

@DatabaseView(LectureResultVU.VIEW_QUERY)
public class LectureResultVU {


    String lecCode;

    String lecInstructorId;

    String classId;

    String subjectCode;

    String subjectName;

    String classRoomNo;

    String lecDate;

    String dayName;

    String attendedCount;
    String studentsCount;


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

    public String getAttendedCount() {
        return attendedCount;
    }

    public void setAttendedCount(String attendedCount) {
        this.attendedCount = attendedCount;
    }

    public String getStudentsCount() {
        return studentsCount;
    }

    public void setStudentsCount(String studentsCount) {
        this.studentsCount = studentsCount;
    }

    public static final String VIEW_QUERY =  "    SELECT l.* ,\n" +
            "        (SELECT COUNT(lecCode) from lectureattendance where lecCode = l.lecCode) as attendedCount ,\n" +
            "        (SELECT studentsCount from InstructorClasses where classId = l.classId) as studentsCount\n" +
            "        From Lectures l";
}
