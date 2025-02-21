package com.examples.ontime.repository.server.response;

import com.examples.ontime.repository.db.tables.ClassStudents;
import com.examples.ontime.repository.db.tables.Instructor;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.repository.server.model.ClassReportModel;
import com.examples.ontime.repository.server.model.StudentClassModel;
import com.examples.ontime.repository.server.model.StudentModel;
import com.google.gson.annotations.SerializedName;

import java.util.List;


public class ResponseData {

    @SerializedName("Classes")
    List<InstructorClasses> classesList;
    @SerializedName("Students")
    List<ClassStudents> studentsList;


    @SerializedName("instructorUser")
    Instructor instructorModel;

    @SerializedName("studentUser")
    StudentModel studentModel;


    @SerializedName("registeredClasses")
    List<StudentClassModel> studentRegisteredClassesList;


    @SerializedName("myClassReport")
    List<ClassReportModel> classReportList;


    public List<InstructorClasses> getClassesList() {
        return classesList;
    }


    public List<ClassStudents> getStudentsList() {
        return studentsList;
    }


    public Instructor getInstructorModel() {
        return instructorModel;
    }

    public StudentModel getStudentModel() {
        return studentModel;
    }


    public List<StudentClassModel> getStudentRegisteredClassesList() {
        return studentRegisteredClassesList;
    }


    public List<ClassReportModel> getClassReportList() {
        return classReportList;
    }
}

