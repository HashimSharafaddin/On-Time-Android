package com.examples.ontime.repository.server.response;


import com.google.gson.annotations.SerializedName;

public class ResponseObject   {

    @SerializedName("result")
    Result result;

    @SerializedName("Data")
    ResponseData data;


    public Result getResult() {
        return result;
    }

    public void setResult(Result result) {
        this.result = result;
    }

    public ResponseData getData() {
        return data;
    }

    public void setData(ResponseData data) {
        this.data = data;
    }
}
