package com.examples.ontime.repository.server.consumer;

import com.examples.ontime.repository.server.request.TransferRequest;
import com.examples.ontime.repository.server.response.ResponseObject;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Multipart;
import retrofit2.http.POST;
import retrofit2.http.Part;
import retrofit2.http.Query;



public interface ApiInterface {


    @POST("auth/instructorlogin.php")
    Call<ResponseObject> checkLoginInstructor(@Body RequestObject requestObject);

    @POST("auth/studentlogin.php")
    Call<ResponseObject> checkLoginStudent(@Body RequestObject requestObject);


    @GET("instructorApi.php?getClassesWithStudents")
    Call<ResponseObject> getClassesWithStudents(@Query("requestParams") String requstObject);


    @POST("action/transferLectures.php")
    Call<ResponseObject> transferLectures(@Body TransferRequest requstObject);



    @GET("studentApi.php?getRegisteredClasses")
    Call<ResponseObject> getRegisteredClasses(@Query("requestParams") String requstObject);


    @GET("studentApi.php?getClassReport")
    Call<ResponseObject> getClassReport(@Query("requestParams") String requstObject);



    @Multipart
    @POST("action/addExcuse.php") // Replace with your actual endpoint URL
    Call<ResponseObject> uploadExcuse(
            @Part("student_id") RequestBody studentId,
            @Part("class_id") RequestBody classId,
            @Part("lec_id") RequestBody lecId,
            @Part("lec_code") RequestBody lecCode,
            @Part("title") RequestBody title,
            @Part("body") RequestBody body,
            @Part MultipartBody.Part photo
    );



}