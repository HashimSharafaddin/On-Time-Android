package com.examples.ontime.activities.instructor.main.allClasses;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.examples.ontime.R;
import com.examples.ontime.activities.base.BaseFragment;
import com.examples.ontime.activities.instructor.classDetails.InstClassDetailsActivity;
import com.examples.ontime.activities.instructor.main.InstructorMainViewModel;
import com.examples.ontime.adapters.InstructorClassesAdapter;
import com.examples.ontime.databinding.FragmentAllClassesInstructorBinding;
import com.examples.ontime.databinding.FragmentHomeInstructorBinding;
import com.examples.ontime.event.ItemListClickEvent;
import com.examples.ontime.repository.db.tables.InstructorClasses;
import com.examples.ontime.util.CommonMethods;
import com.google.android.material.tabs.TabLayout;

import org.greenrobot.eventbus.EventBus;
import org.greenrobot.eventbus.Subscribe;

import java.util.ArrayList;
import java.util.List;

public class AllClassesInstructorFragment extends BaseFragment {


    InstructorMainViewModel viewModel;
    FragmentAllClassesInstructorBinding binding;
    List<InstructorClasses> instructorClassesList = new ArrayList<>();
    InstructorClassesAdapter adapter;


    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        binding = FragmentAllClassesInstructorBinding.inflate(inflater, container, false);
        getInstructorData();
        initToolbar();
        initRecyclerView();
        setTabListener();
        return binding.getRoot();
    }

    @Override
    public InstructorMainViewModel getViewModel() {
        viewModel = new ViewModelProvider(this).get(InstructorMainViewModel.class);
        return viewModel;
    }


    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
//        getClassesListFromDb("");
        getClassesListFromDb(CommonMethods.getCurrentDayNameShort());

    }



    void initToolbar(){
        if(((AppCompatActivity) getActivity())!=null) {
            ((AppCompatActivity) getActivity()).setSupportActionBar( binding.toolbar);
            ((AppCompatActivity) getActivity()). getSupportActionBar().setTitle(getString(R.string.classes));
            ((AppCompatActivity) getActivity()). getSupportActionBar().setDisplayShowHomeEnabled(false);
        }
    }



    private void setTabListener() {

        binding.switchClasses.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                switch (tab.getPosition()){
                    case 0:
                        getClassesListFromDb(CommonMethods.getCurrentDayNameShort());
                        break;

                    case 1:
                        getClassesListFromDb("");
                        break;
                }
            }
            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}
            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });

    }

    void initRecyclerView(){
        binding.rvClasses.setLayoutManager(new LinearLayoutManager(requireContext(), RecyclerView.VERTICAL, false));
        adapter = new InstructorClassesAdapter(instructorClassesList, getContext() , 1);
        binding.rvClasses.setAdapter(adapter);
    }


    void getClassesListFromDb(String day){

        viewModel.getInstructorClassesList(day).observe(getViewLifecycleOwner(), classes -> {
            instructorClassesList.clear();
            instructorClassesList.addAll(classes);
            adapter.notifyDataSetChanged();
        });

    }





    @Subscribe
    public void onClassClickEvent(ItemListClickEvent event) {
        InstructorClasses model = instructorClassesList.get(event.getAdapterPosition());
        Intent intent = new Intent(getContext(), InstClassDetailsActivity.class);
        intent.putExtra("class_id", model.getClassId());
        startActivity(intent);
    }


    @Override
    public void onStart() {
        super.onStart();
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
    }

    @Override
    public void onResume() {
        super.onResume();
        if (!EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().register(this);
    }

    @Override
    public void onStop() {
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
        super.onStop();
    }

    @Override
    public void onPause() {
        super.onPause();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }

    @Override
    public void onDestroy() {
        super.onDestroy();
        if (EventBus.getDefault().isRegistered(this))
            EventBus.getDefault().unregister(this);
    }





}