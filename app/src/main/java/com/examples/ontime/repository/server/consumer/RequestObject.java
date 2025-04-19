package com.examples.ontime.repository.server.consumer;


import com.examples.ontime.repository.server.request.ExcuseRequest;
import com.examples.ontime.repository.server.request.TransferRequest;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.annotations.Expose;

import java.io.Serializable;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.http.Part;

public class RequestObject implements Serializable {

    public RequestObject(int requestCode) {
        RequestCode = requestCode;
    }

    public RequestObject() {
    }

//    @Expose
    int RequestCode;

    @Expose
    String email;

    @Expose
    String password;


    @Expose
    String instructorID;

    @Expose
    String studentID;

    @Expose
    String classID;


    TransferRequest transferRequest;

    ExcuseRequest excuseRequest;


    public int getRequestCode() {
        return RequestCode;
    }

    public void setRequestCode(int requestCode) {
        RequestCode = requestCode;
    }




    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public String getInstructorID() {
        return instructorID;
    }

    public void setInstructorID(String instructorID) {
        this.instructorID = instructorID;
    }

    public String getStudentID() {
        return studentID;
    }

    public void setStudentID(String studentID) {
        this.studentID = studentID;
    }


    public String getClassID() {
        return classID;
    }

    public void setClassID(String classID) {
        this.classID = classID;
    }


    public TransferRequest getTransferRequest() {
        return transferRequest;
    }

    public void setTransferRequest(TransferRequest transferRequest) {
        this.transferRequest = transferRequest;
    }

    public ExcuseRequest getExcuseRequest() {
        return excuseRequest;
    }

    public void setExcuseRequest(ExcuseRequest excuseRequest) {
        this.excuseRequest = excuseRequest;
    }

    @Override
    public String toString() {

        Gson gson = new GsonBuilder().excludeFieldsWithoutExposeAnnotation().create();
        return gson.toJson(this);
    }
}
