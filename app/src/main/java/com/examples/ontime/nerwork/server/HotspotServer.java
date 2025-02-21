package com.examples.ontime.nerwork.server;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;


import com.examples.ontime.event.NewClientEnterEvent;

import org.greenrobot.eventbus.EventBus;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.net.SocketException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HotspotServer {

    public static final int timeout = 10000;
    public static final int PORT_NUMBER = 2999;
    private ServerSocket serverSocket;
    private Thread serverThread;
    private boolean running = false;

//    private Context context;

    public void Start() {
        try {
            serverSocket = new ServerSocket(PORT_NUMBER);
            serverThread = new Thread(this::Accept);
            serverThread.start();
            running = true;
        } catch (IOException e) {
            Log.e("MYLOG", "Server.Start(): " + e.getMessage());
        }
    }




    private void Accept() {
        try {
            while (!serverSocket.isClosed()) {
                ExecutorService threadPool = Executors.newFixedThreadPool(10); // 10 clients max
                while (true) {

                    Socket clientSocket = serverSocket.accept();
                    clientSocket.setKeepAlive(true);
                    clientSocket.setSoTimeout(timeout);
                    threadPool.execute(new MyClientHandler(this,clientSocket));

//                    MyClientHandler clientHandler = new  MyClientHandler(this, clientSocket);
//                    Thread clientThread = new Thread(clientHandler);
//                    clientThread.start();

                    new Handler(Looper.getMainLooper()).post(() -> {
                        EventBus.getDefault().post(new NewClientEnterEvent());
                    });


                }



            }
        } catch (SocketException e) {

            Log.e("MYLOG", "Server . SocketException: " + e.getMessage());
        } catch (IOException e) {
            Log.e("MYLOG", "Server.Accept(). IOException: " + e.getMessage());
        }
    }



    public boolean isRunning() {
        return running;
    }


    public void Stop() {
        try {
            serverSocket.close();
            running = false;
        } catch (IOException e) {
            Log.e("MYLOG","Server.Stop(). IOException: " + e.getMessage());
        } finally {

            try {
                serverThread.join();
            } catch (InterruptedException e) {
                Log.d("MYLOG", "Server.Stop(). InterruptedException:  " + e.getMessage());
            }
        }
    }


    // notify

//                ConnectionDetails connectionDetails = ConnectionDetails.getInstance();
//                connectionDetails.setIp(Utils.getIPAddress(true));
//                connectionDetails.setPort(serverSocket.getLocalPort());


//                SocketHolder.setSocket(client);
//                acceptConnectionTaskUpdate.StartDataTransfer();
//                logd("Accepted connection");




    private static final String TAG = "===MyServer";


    private void logd(String log) {
        Log.d(TAG,log);
    }

//         if(!SocketHolder.getSocket().isConnected()) {
//        Log.d(com.examples.smartattendance.Tasks.FileReceiverTask.TAG,"Socket is closed... Can't perform file receiving Task...");
//        return null;
//    }
}