package com.examples.ontime.nerwork.client;


import static com.examples.ontime.nerwork.server.HotspotResponse.ResponseCodes.error;
import static com.examples.ontime.nerwork.server.HotspotServer.timeout;

import android.os.Handler;
import android.os.Looper;

import com.examples.ontime.event.MessageFromServerEvent;
import com.examples.ontime.nerwork.server.HotspotResponse;

import org.greenrobot.eventbus.EventBus;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.net.SocketException;
import java.util.Objects;

public class ClientSocketManager {
    private static ClientSocketManager instance;
    private Socket socket;
    private PrintWriter output;
    private BufferedReader input;
    private static final int SERVER_PORT = 2999;
    private boolean isConnected = false;

    private  String SERVER_IP ="";
    private ClientSocketManager() {
        // Private constructor to prevent direct instantiation
    }

    public static synchronized ClientSocketManager getInstance() {
        if (instance == null) {
            instance = new ClientSocketManager();
        }
        return instance;
    }

    public void connect(String SERVER_IP) {
        new Thread(() -> {

            this.SERVER_IP = SERVER_IP;
        if (isConnected) return; // Avoid multiple connections
        try {
            socket = new Socket(SERVER_IP, SERVER_PORT);
            socket.setKeepAlive(true);
            socket.setSoTimeout(timeout);
//            socket.setTcpNoDelay(true);
            output = new PrintWriter(socket.getOutputStream(), true);
            input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
            isConnected = true;
        }
        catch (IOException e) {
            e.printStackTrace();
        }
        }).start();

    }


    public void sendMessage(String message) {

        System.out.println("Client Socket :  sendMessage" );


        new Thread(() -> {
            try {
                if (!socket.isClosed()) {
                    System.out.println("Client Socket :  socket not closed" );

                    // Send message from client
                    output.println(message);  // write the message to output stream

                    // Receive and display server response
                    String serverResponse = "";
                    while (true) {
                        // Receive server response
                        serverResponse = input.readLine();
                        if (serverResponse == null) {

                            HotspotResponse hotspotResponse = new  HotspotResponse(error.getValue(), "Server disconnected.", "server");
                            new Handler(Looper.getMainLooper()).post(() -> {
                                EventBus.getDefault().post(new MessageFromServerEvent(hotspotResponse));
                            });
                            System.out.println("Server disconnected.");
                            return;
                        }
                        else  {
                            System.out.println("Server Response." + serverResponse);

                            HotspotResponse hotspotResponse = HotspotResponse.fromJSON(serverResponse);
                            new Handler(Looper.getMainLooper()).post(() -> {
                                EventBus.getDefault().post(new MessageFromServerEvent(hotspotResponse));
                            });
                        }
                    }
                }
                else {
                    HotspotResponse hotspotResponse = new  HotspotResponse(error.getValue(), "socket is closed", "server");
                    new Handler(Looper.getMainLooper()).post(() -> {
                        EventBus.getDefault().post(new MessageFromServerEvent(hotspotResponse));
                    });
                }
            }
            catch (SocketException e) { // TODO: Socket probably closed
            }
            catch (IOException e) {

                if (Objects.requireNonNull(e.getMessage()).contains("Stream closed")) { // Handle stream closed gracefully
                    System.err.println("Stream closed. Attempting to reconnect...");

                    try {  // Try to re-establish the connection
                        socket = new Socket(SERVER_IP, SERVER_PORT);
                        input = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                        output = new PrintWriter(socket.getOutputStream(), true);
                        // Send a reconnection message (optional)
                        sendMessage("Reconnecting...");
                    } catch (IOException re) {
                        System.err.println("Reconnection failed: " + re.getMessage());
                        // Handle reconnection failure
                    }
                } else {
                    // Handle other IOExceptions appropriately
                    e.printStackTrace();
                }
            }
        }).start();
    }


    public void disconnect() {
        try {
            if (socket != null) {
                socket.close();
                isConnected = false;
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public boolean isConnected() {
        return isConnected;
    }
}
