package com.examples.ontime.repository.server.response;
import com.google.gson.annotations.SerializedName;

public class  Result   {
    @SerializedName("err_msg")
    String ErrorMessage="";

    @SerializedName("err_no")
    int ErrorNumber;


    public String getErrorMessage() {
        if (ErrorMessage==null)
            return "error";
        return ErrorMessage;
    }

    public void setErrorMessage(String errorMessage) {
        ErrorMessage = errorMessage;
    }

    public int getErrorNumber() {
        return ErrorNumber;
    }

    public void setErrorNumber(int errorNumber) {
        ErrorNumber = errorNumber;
    }



}
