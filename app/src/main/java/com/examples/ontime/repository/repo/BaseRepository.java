package com.examples.ontime.repository.repo;

import android.content.Context;

import com.examples.ontime.repository.db.DatabaseCreator;
import com.examples.ontime.repository.server.consumer.WebServiceConnection;

import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

/**
 *  on 12/29/2024.
 */
public class BaseRepository {


    public static BaseRepository getInstance(Context context) { return new BaseRepository(context); }
    WebServiceConnection webServiceResp;
    public DatabaseCreator mDb;
    public Executor executor = Executors.newSingleThreadExecutor();


    public BaseRepository(Context context) {
        mDb = DatabaseCreator.getInstance(context);
        webServiceResp = new WebServiceConnection();
    }

    public void setWebServiceObject(Context context ) {
        webServiceResp = new WebServiceConnection();
    }

    public WebServiceConnection getWebServiceObject() {
        return webServiceResp;
    }

//    public DataBaseResp getDataBaseResp() {
//        return dataBaseResp;
//    }





}
