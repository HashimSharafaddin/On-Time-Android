package com.examples.ontime.nerwork.client;

import org.json.JSONException;
import org.json.JSONObject;

public class ClientMessage {

    private int messageType;
    private String sender;
    private final String message;
    private  double direction = 0;
    private  double distance = 0;


    public ClientMessage(int messageType, String message, String sender ) {
        this.message = message;
        this.messageType = messageType;
        this.sender = sender;
    }

    public int getMessageType() {
        return messageType;
    }

    public void setMessageType(int messageType) {
        this.messageType = messageType;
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

    public double getDirection() {
        return direction;
    }

    public void setDirection(double direction) {
        this.direction = direction;
    }

    public double getDistance() {
        return distance;
    }

    public void setDistance(double distance) {
        this.distance = distance;
    }

    public static ClientMessage fromJSON(String json) {
        try {
            JSONObject messageJSON = new JSONObject(json);
            if( messageJSON.has("messageType") &&  messageJSON.has("message") ) {
                String author = "";
                if(messageJSON.has("author"))
                    author = messageJSON.getString("author");
                int code = messageJSON.getInt("messageType");
                String content = messageJSON.getString("message");



                double drctn = 0.0;
                double dstnc = 0.0;
                if( messageJSON.has("distance") &&  messageJSON.has("direction") ) {
                    drctn = messageJSON.getDouble("direction");
                    dstnc = messageJSON.getDouble("distance");
                }


                ClientMessage finalMsg = new ClientMessage(code,content, author);
                finalMsg.setDistance(dstnc);
                finalMsg.setDirection(drctn);

                return finalMsg;
            }
            else {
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
            messageJSON.put("messageType", getMessageType());
            messageJSON.put("author", getSender());
            messageJSON.put("message", getMessage());

                messageJSON.put("distance", getDistance());
                messageJSON.put("direction", getDirection());

            return messageJSON.toString();
        }
        catch (JSONException e) {

            return "{\"type\": \"error\", \"reason\": \"JSONException\"}";
        }
    }



    public enum MessageCodes {
        ConnectionRequest(1),
        SubmitPresent(2),
        FiniShConnection(3);

        int mValue;

        MessageCodes(int value) {
            mValue = value;
        }

        public int getValue() {
            return mValue;
        }
    }


}
