package com.examples.ontime.nerwork.server;

import org.json.JSONException;
import org.json.JSONObject;

public class HotspotResponse {

    private int responseCode;
    private String sender;
    private final String message;


    public HotspotResponse(int responseCode, String message, String sender ) {
        this.message = message;
        this.responseCode = responseCode;
        this.sender = sender;
    }

    public int getResponseCode() {
        return responseCode;
    }

    public void setResponseCode(int responseCode) {
        this.responseCode = responseCode;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getMessage() {
        return message;
    }


    public static HotspotResponse fromJSON(String json) {
        try {
            JSONObject messageJSON = new JSONObject(json);
            if( messageJSON.has("code") &&  messageJSON.has("message") ) {


                String author = "";
                if(messageJSON.has("author")) {
                    author = messageJSON.getString("author");
                }
                int code = messageJSON.getInt("code");
                String content = messageJSON.getString("message");
                return new HotspotResponse(code,content, author);
            } else {
                return null;
            }
        }
        catch (JSONException e) {
            return null;
        }
    }


    public String toJSON() {
        try {
            JSONObject messageJSON = new JSONObject();
            messageJSON.put("code", getResponseCode());
            messageJSON.put("author", getSender());
            messageJSON.put("message", getMessage());
            return messageJSON.toString();
        }
        catch (JSONException e) {
//            Utils.showErrorDialog("Message.toJSON. JSONException", "Error: " + e.getMessage());
            return "{\"type\": \"error\", \"reason\": \"JSONException\"}";
        }
    }







    public enum ResponseCodes {
        ConnectionAccepted(10),
        PresentConfirm(20),
        error(30),
        Finish(40);
        int mValue;
        ResponseCodes(int value) {
            mValue = value;
        }
        public int getValue() {
            return mValue;
        }
    }

}

