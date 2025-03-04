package com.examples.ontime.nerwork.server;


import android.os.Handler;
import android.os.Looper;
import android.util.Log;


import com.examples.ontime.event.ClientMessageEvent;
import com.examples.ontime.nerwork.client.ClientMessage;

import org.greenrobot.eventbus.EventBus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;


public class MyClientHandler implements Runnable {

    final HotspotServer server;
    private final Socket clientSocket;

    public MyClientHandler(HotspotServer server, Socket clientSocket) {
        this.clientSocket = clientSocket;
        this.server = server;
    }

    // handle client here
    @Override
    public void run() {
        handleClientsMessages();
    }



    void handleClientsMessages(){
        try {
            while (true) {
                InputStreamReader inputStreamReader = new InputStreamReader(clientSocket.getInputStream());
                BufferedReader bufferedReader = new BufferedReader(inputStreamReader);

                // reading the message
                String nMessage = bufferedReader.readLine();
                if (nMessage == null) {
                    // Handle client disconnection
                    return;
                }

            Log.e("handleClientsMessages", "msg: "+nMessage );

            ClientMessage clientMessage =  ClientMessage.fromJSON(nMessage);
            PrintWriter out = new PrintWriter(clientSocket.getOutputStream(), true);

            // Read and echo messages
            String serverResponse = "";


          assert clientMessage != null;
           if (clientMessage.getMessageType()== ClientMessage.MessageCodes.ConnectionRequest.getValue()){
                serverResponse = getSuccessConnectionResponse().toJSON();
               out.println(serverResponse);
           }
            else if (clientMessage.getMessageType()== ClientMessage.MessageCodes.SubmitPresent.getValue()){
                serverResponse = getSuccessAttendanceResponse().toJSON();
               out.println(serverResponse);

//                serverResponse = "Received from client: " + nMessage;
            }
            else if (clientMessage.getMessageType()== ClientMessage.MessageCodes.FiniShConnection.getValue()){
                inputStreamReader.close();
                clientSocket.close();
                return;
            }
            else {
                serverResponse = "Received from client: " + nMessage;
               out.println(serverResponse);
           }

            new Handler(Looper.getMainLooper()).post(() -> {
                ClientMessage clientMessage11 = ClientMessage.fromJSON(nMessage);
                EventBus.getDefault().post(new ClientMessageEvent(clientMessage11));
            });

            out.println(serverResponse);
            // finally it is very important
            // that you close the sockets
//            inputStreamReader.close();
//            clientSocket.close();
        }
        }
        catch (IOException e) {
            e.printStackTrace();
        }
    }


    HotspotResponse getSuccessConnectionResponse(){
        return new HotspotResponse(HotspotResponse.ResponseCodes.ConnectionAccepted.getValue(),"Connected","Server");
    }

    HotspotResponse getSuccessAttendanceResponse(){
        return new HotspotResponse(HotspotResponse.ResponseCodes.PresentConfirm.getValue(),"Success","Server");
    }

}
