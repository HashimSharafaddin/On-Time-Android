package com.examples.ontime.repository.server.model;


import com.examples.ontime.repository.db.tables.LectureAttendance;
import com.examples.ontime.repository.db.tables.Lectures;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class LecturePost {



    @SerializedName("lectureItem")
    Lectures lecture;

    @SerializedName("lectureDtlList")
    List<LectureAttendance> lectureAttendanceList;

    public Lectures getLecture() {
        return lecture;
    }

    public void setLecture(Lectures lecture) {
        this.lecture = lecture;
    }

    public List<LectureAttendance> getLectureAttendanceList() {
        return lectureAttendanceList;
    }

    public void setLectureAttendanceList(List<LectureAttendance> lectureAttendanceList) {
        this.lectureAttendanceList = lectureAttendanceList;
    }
}
