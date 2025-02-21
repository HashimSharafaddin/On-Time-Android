package com.examples.ontime.repository.server.consumer;

import com.examples.ontime.repository.server.request.TransferRequest;
import com.examples.ontime.repository.server.response.ResponseObject;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.POST;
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


}