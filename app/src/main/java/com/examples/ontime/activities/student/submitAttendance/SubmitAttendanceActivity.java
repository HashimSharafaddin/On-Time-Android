package com.examples.ontime.activities.student.submitAttendance;

import static com.examples.ontime.nerwork.utils.WifiUtils.getHotspotIpAddress;
import static com.examples.ontime.util.SharedPreferenceHelper.studentAcademicNo;
import static com.examples.ontime.util.SharedPreferenceHelper.studentID;

import androidx.lifecycle.ViewModelProvider;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.view.View;
import android.widget.Toast;

import com.examples.ontime.activities.base.BaseActivity;
import com.examples.ontime.activities.student.main.StudentMainActivity;
import com.examples.ontime.activities.student.main.StudentMainViewModel;

import com.examples.ontime.databinding.ActivitySubmitAttendanceBinding;
import com.examples.ontime.event.MessageFromServerEvent;
import com.examples.ontime.nerwork.client.ClientMessage;
import com.examples.ontime.nerwork.client.ClientSocketManager;
import com.examples.ontime.nerwork.server.HotspotResponse;
import com.examples.ontime.util.SharedPreferenceHelper;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

public class SubmitAttendanceActivity extends BaseActivity {
    ActivitySubmitAttendanceBinding binding;
    StudentMainViewModel mViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySubmitAttendanceBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        initListeners();
    }

    @Override
    public StudentMainViewModel getViewModel() {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(getApplication()).create(StudentMainViewModel.class);
        return mViewModel;
    }



    void initListeners(){
        binding.btnPresent.setOnClickListener(view -> {
            sendAttendanceMessage();
        });

        binding.btnFinish.setOnClickListener(view -> {
            startActivity(new Intent(getApplicationContext(), StudentMainActivity.class));
            finish();
        });
    }


    Handler handler = new Handler();



    String hostIp;
    void sendMsgToHost(String message){
        if (hostIp==null) hostIp = getHotspotIpAddress(getApplicationContext());
        if (hostIp!=null){
            handler.postDelayed(() -> {ClientSocketManager.getInstance().sendMessage(message);}, 500);
        }
    }





    void sendAttendanceMessage(){
        String sId = SharedPreferenceHelper.getSharedPreferenceString(this,studentID,"");
        String sAcademicNo = SharedPreferenceHelper.getSharedPreferenceString(this,studentAcademicNo,"");
        String classID = getIntent().getStringExtra("c_id");
        String msg = "class_id="+classID+"&user_id="+sId+"&academic_no="+sAcademicNo;

        ClientMessage message = new ClientMessage(ClientMessage.MessageCodes.SubmitPresent.getValue(),msg,studentAcademicNo);

        binding.ivProgress.setVisibility(View.VISIBLE);

        sendMsgToHost(message.toJSON());
    }


    void sendFinishMessage(){
        String msg = "Finish";
        ClientMessage message = new ClientMessage(ClientMessage.MessageCodes.SubmitPresent.getValue(),msg,studentAcademicNo);
        sendMsgToHost(message.toJSON());
    }



    @Subscribe
    public void MessageFromServer(MessageFromServerEvent event) {
        if (event.getHotspotResponse().getResponseCode()== HotspotResponse.ResponseCodes.PresentConfirm.getValue()){
            binding.llPresent.setVisibility(View.GONE);
            binding.llSuccess.setVisibility(View.VISIBLE);
            sendFinishMessage();
        }
        else {

            binding.ivProgress.setVisibility(View.GONE);
            Toast.makeText(getApplicationContext(), event.getHotspotResponse().getMessage(),Toast.LENGTH_SHORT).show();
        }
    }






    @Override
    public void onResume() {
        super.onResume();
        if (!EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().register(this);
        }
    }


    @Override
    public void onStop() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this);
        }
        super.onStop();
    }



}