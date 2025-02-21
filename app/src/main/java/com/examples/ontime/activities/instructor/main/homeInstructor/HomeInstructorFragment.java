package com.examples.ontime.activities.instructor.main.homeInstructor;

import static com.examples.ontime.util.SharedPreferenceHelper.lastDataUpdate;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import androidx.lifecycle.ViewModelProvider;

import android.os.Handler;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import com.examples.ontime.R;
import com.examples.ontime.activities.auth.LoginOptionsActivity;
import com.examples.ontime.activities.base.BaseFragment;
import com.examples.ontime.activities.instructor.main.InstructorMainViewModel;
import com.examples.ontime.databinding.FragmentHomeInstructorBinding;

import com.examples.ontime.repository.server.consumer.RequestObject;
import com.examples.ontime.repository.server.consumer.WebServiceConnection;
import com.examples.ontime.repository.server.request.TransferRequest;
import com.examples.ontime.util.CommonMethods;
import com.examples.ontime.util.SharedPreferenceHelper;

import java.util.ArrayList;


public class HomeInstructorFragment extends BaseFragment {

    InstructorMainViewModel viewModel;
    FragmentHomeInstructorBinding binding;


    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentHomeInstructorBinding.inflate(inflater,container,false);
        getInstructorData();
//        initToolbar();
        return binding.getRoot();
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        initListeners();
        initObservers();
        initViews();
    }





    @Override
    public InstructorMainViewModel getViewModel() {
        viewModel = new ViewModelProvider(this).get(InstructorMainViewModel.class);
        return viewModel;
    }


    void initViews(){
        String lastUpdate = SharedPreferenceHelper.getSharedPreferenceString(requireContext(),lastDataUpdate, "");
        binding.tvLastUpdate.setText(lastUpdate);
//        binding.tvLastUpdate.setText(" Last update : "+lastUpdate);


         Handler handler = new Handler();
         handler.postDelayed(() -> {
             if (instructorData!=null) binding.tvInstructorName.setText(instructorData.getInstructorName());
             }, 200);


    }



    void initListeners(){

        binding.llUpdateData.setOnClickListener(view -> {
            if (instructorData!=null){
                updateDataFromServer(instructorData.getInstructorId());
                observeUpdatedData();
            }
        });


        binding.llTransferData.setOnClickListener(view -> {

            TransferRequest request = viewModel.getLectureTransferPost();

            if (request.getLecturePost()!=null){
                transfer(request,instructorData.getInstructorId());
            }
            else {
                Toast.makeText(getContext(), "No data to transfer", Toast.LENGTH_SHORT).show();
            }

        });

        binding.btnLogOut.setOnClickListener(view -> {
            logOut();
        });
    }



    void updateDataFromServer(String id){
        ShowProgress("Update data","please wait",getContext());
        RequestObject rqstObjectItem = new RequestObject();
        rqstObjectItem.setRequestCode(WebServiceConnection.getInstructorClasses);
        rqstObjectItem.setInstructorID(id);
        viewModel.request(rqstObjectItem, viewModel.classesListDataMLD);
    }





    void initObservers(){
        viewModel.classesListDataMLD.observe(getViewLifecycleOwner(), obj -> {
            HideProgress();

            if (obj.getResult().getErrorNumber() == 0 && obj.getData()!=null) {

                if (obj.getData().getClassesList()!=null){ // save instructor data
                    viewModel.saveClassesList(obj.getData().getClassesList());
                }

                if (obj.getData().getStudentsList()!=null){ // save students data
                    viewModel.saveStudentsList(obj.getData().getStudentsList());
                }

            }
            else if (obj.getResult().getErrorNumber() == 1) {
                viewModel.saveClassesList(new ArrayList<>());
                viewModel.saveStudentsList(new ArrayList<>());
            }

            else { // another error
                String err = obj.getResult().getErrorMessage();
                Toast.makeText(getContext(),err,Toast.LENGTH_SHORT).show();
            }

            SharedPreferenceHelper.setSharedPreferenceString(requireContext(),lastDataUpdate, CommonMethods.getDateWithTime());
            binding.tvLastUpdate.setText(" Last update : "+CommonMethods.getDateWithTime());

        });


        viewModel.getClassesCount().observe(getViewLifecycleOwner(), s -> binding.tvClassesCount.setText(s));
        viewModel.getSubjectsCount().observe(getViewLifecycleOwner(), s -> binding.tvSubjectsCount.setText(s));
        viewModel.getUnTransferredLecturesCount().observe(getViewLifecycleOwner(), s -> {
            int count = Integer.parseInt(s);
            if (count>0) binding.tvDataTransferCount.setText(String.valueOf(count));
            else binding.tvDataTransferCount.setText("");
        });




        viewModel.transferDataResponseMLD.observe(getViewLifecycleOwner(), obj -> {
            HideProgress();
            if (obj.getResult().getErrorNumber() == 0) {
                viewModel.postTransferredLectures();  // post transferred
            }
            else { // another error
                Toast.makeText(getContext(),obj.getResult().getErrorMessage(),Toast.LENGTH_SHORT).show();
            }
        });



    }



    void observeUpdatedData(){
        viewModel.getUpdatesClassesList().observe(getViewLifecycleOwner(), itemList -> {});
        viewModel.getUpdatesStudentsList().observe(getViewLifecycleOwner(), itemList -> {});
    }




    void logOut(){
        viewModel.deleteInstructorData();
        SharedPreferenceHelper.setSharedPreferenceBoolean(requireContext(),SharedPreferenceHelper.isStudentLoggedIn,false);
        SharedPreferenceHelper.setSharedPreferenceBoolean(requireContext(),SharedPreferenceHelper.isInstructorLoggedIn,false);

        requireActivity().finish();
        startActivity(new Intent(requireContext(), LoginOptionsActivity.class));
    }




    void transfer(TransferRequest request,String id){
        ShowProgress("Transfer Data","please wait",getContext());
        RequestObject rqstObjectItem = new RequestObject();
        rqstObjectItem.setRequestCode(WebServiceConnection.transferLectures);
        rqstObjectItem.setInstructorID(id);
        rqstObjectItem.setTransferRequest(request);
        viewModel.request(rqstObjectItem, viewModel.transferDataResponseMLD);
    }



}