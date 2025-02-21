package com.examples.ontime.repository.db.views;


import androidx.room.DatabaseView;

@DatabaseView(LectureDetailsVU.VIEW_QUERY)
public class LectureDetailsVU {


    String studentId;
    String studentAcademicNo;
    String studentName;
    String lecCode;
    String lecDate;
    String subjectCode;
    String subjectName;
    String classroomNo;
    String attendStatusFlag;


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

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getLecCode() {
        return lecCode;
    }

    public void setLecCode(String lecCode) {
        this.lecCode = lecCode;
    }

    public String getLecDate() {
        return lecDate;
    }

    public void setLecDate(String lecDate) {
        this.lecDate = lecDate;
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

    public String getClassroomNo() {
        return classroomNo;
    }

    public void setClassroomNo(String classroomNo) {
        this.classroomNo = classroomNo;
    }

    public String getAttendStatusFlag() {
        return attendStatusFlag;
    }

    public void setAttendStatusFlag(String attendStatusFlag) {
        this.attendStatusFlag = attendStatusFlag;
    }

    public static final String VIEW_QUERY =  "SELECT\n" +
            "        s.studentId,\n" +
            "        s.studentAcademicNo,\n" +
            "        s.studentName,\n" +
            "        l.lecCode,\n" +
            "        l.lecDate,\n" +
            "        c.subjectCode,\n" +
            "        c.classroomNo,\n" +
            "        c.subjectName,\n" +
            "\n" +
            "        CASE   WHEN la.studentId IS NOT NULL THEN '1'   ELSE '0'  END AS attendStatusFlag \n" +
            "        FROM     ClassStudents s\n" +
            "        JOIN     InstructorClasses c ON s.classId = c.classId\n" +
            "        JOIN     Lectures l ON c.classId = l.classId\n" +
            "        LEFT JOIN    LectureAttendance la ON s.studentId = la.studentId AND l.lecCode = la.lecCode;";

}
