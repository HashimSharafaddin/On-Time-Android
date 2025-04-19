package com.examples.ontime.repository.server.request;


import com.examples.ontime.repository.server.model.LecturePost;
import com.google.gson.annotations.SerializedName;

import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;

public class ExcuseRequest {


    public ExcuseRequest(RequestBody studentId, RequestBody classId, RequestBody lecId, RequestBody lecCode, RequestBody title, RequestBody body, MultipartBody.Part photo) {
        this.studentId = studentId;
        this.classId = classId;
        this.lecId = lecId;
        this.lecCode = lecCode;
        this.title = title;
        this.body = body;
        this.photo = photo;
    }

    RequestBody studentId;

    RequestBody classId;
    RequestBody lecId;
    RequestBody lecCode;
    RequestBody title;
    RequestBody body;
    MultipartBody.Part photo;


    public RequestBody getStudentId() {
        return studentId;
    }

    public void setStudentId(RequestBody studentId) {
        this.studentId = studentId;
    }

    public RequestBody getClassId() {
        return classId;
    }

    public void setClassId(RequestBody classId) {
        this.classId = classId;
    }

    public RequestBody getLecId() {
        return lecId;
    }

    public void setLecId(RequestBody lecId) {
        this.lecId = lecId;
    }

    public RequestBody getLecCode() {
        return lecCode;
    }

    public void setLecCode(RequestBody lecCode) {
        this.lecCode = lecCode;
    }

    public RequestBody getTitle() {
        return title;
    }

    public void setTitle(RequestBody title) {
        this.title = title;
    }

    public RequestBody getBody() {
        return body;
    }

    public void setBody(RequestBody body) {
        this.body = body;
    }

    public MultipartBody.Part getPhoto() {
        return photo;
    }

    public void setPhoto(MultipartBody.Part photo) {
        this.photo = photo;
    }
}
