package com.examples.ontime.repository.server.consumer;

import static com.examples.ontime.util.Constants.HostUrl;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.MutableLiveData;

import com.examples.ontime.repository.server.response.ResponseObject;
import com.examples.ontime.repository.server.response.Result;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

public class WebServiceConnection {

    public static final int checkLoginInstructor = 1;
    public static final int checkLoginStudent = 2;
    public static final int getInstructorClasses = 3;
    public static final int transferLectures = 4;
    public static final int getClassesForStudents = 5;
    public static final int getClassesReportForStudents = 6;
    public static final int addExcuse = 10;


    private ApiInterface apiService;
    private String Server_URL = HostUrl;

    public WebServiceConnection() {
         initRetrofit();
    }

    public ApiInterface getApiService() {
        return apiService;
    }


    private void initRetrofit() {

        HttpLoggingInterceptor interceptorHeader = new HttpLoggingInterceptor();
        interceptorHeader.setLevel(HttpLoggingInterceptor.Level.HEADERS);

        HttpLoggingInterceptor interceptorBody = new HttpLoggingInterceptor();
        interceptorBody.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(120, TimeUnit.SECONDS)
                .readTimeout(120, TimeUnit.SECONDS)
                .addInterceptor(interceptorHeader)
                .addInterceptor(interceptorBody)
                .build();

        try {
            Retrofit retrofit = new Retrofit.Builder()
                    .baseUrl(Server_URL)
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();

            apiService = retrofit.create(ApiInterface.class);
        }
        catch (Exception e) {
            Log.e("initRetrofit", "Cannot Connect to Server ( TIMEOUT)");
        }
    }


    public void Request(RequestObject requestObject, MutableLiveData<ResponseObject> data) {

        if (requestObject==null)
            return;

        switch (requestObject.getRequestCode()) {
            case checkLoginInstructor:
                apiService.checkLoginInstructor(requestObject).enqueue(new ResponseCallBacks(data, requestObject));
                break;

            case checkLoginStudent:
                apiService.checkLoginStudent(requestObject).enqueue(new ResponseCallBacks(data, requestObject));
                break;

            case getInstructorClasses:
                apiService.getClassesWithStudents(requestObject.toString()).enqueue(new ResponseCallBacks(data, requestObject));
                break;


            case transferLectures:
                apiService.transferLectures(requestObject.getTransferRequest()).enqueue(new ResponseCallBacks(data, requestObject));
                break;


            case getClassesForStudents:
                apiService.getRegisteredClasses(requestObject.toString()).enqueue(new ResponseCallBacks(data, requestObject));
                break;

            case getClassesReportForStudents:
                apiService.getClassReport(requestObject.toString()).enqueue(new ResponseCallBacks(data, requestObject));
                break;

            case addExcuse:
                apiService.uploadExcuse(requestObject.getExcuseRequest().getStudentId(),
                requestObject.getExcuseRequest().getClassId(),
                requestObject.getExcuseRequest().getLecId(),
                requestObject.getExcuseRequest().getLecCode(),
                requestObject.getExcuseRequest().getTitle(),
                requestObject.getExcuseRequest().getBody(),
                requestObject.getExcuseRequest().getPhoto()
                ).enqueue(new ResponseCallBacks(data, requestObject));
                break;
        }
    }


    public static class ResponseCallBacks implements Callback<ResponseObject> {
        MutableLiveData<ResponseObject> data;
        RequestObject requestObject;
        public ResponseCallBacks(MutableLiveData<ResponseObject> data, RequestObject requestObject) {
            this.data = data;
            this.requestObject = requestObject;
        }

        @Override
        public void onResponse(@NonNull Call<ResponseObject> call, @NonNull Response<ResponseObject> response) {
            try {
                if(response.isSuccessful()) {
                    HandleResponse(response.body());
                }
                else {
                    HandleResponse(createErrorResponse(response.message()));
                }
            }
            catch (Exception e) {
                HandleResponse(createErrorResponse(e.getMessage()));
            }
        }

        @Override
        public void onFailure(Call<ResponseObject> call, Throwable t) {
            HandleResponse(createErrorResponse(t.getMessage()));
        }

        private ResponseObject createErrorResponse(String message) {
            ResponseObject responseObject = new ResponseObject();
            Result result = new Result();
            result.setErrorMessage(message);
            result.setErrorNumber(10);
            responseObject.setResult(result);
            return responseObject;
        }

        private void HandleResponse(ResponseObject responseObject) {
            data.setValue(responseObject);
        }
    }


}
