package com.examples.ontime.activities.instructor.main

import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.Navigation
import androidx.navigation.ui.NavigationUI
import com.examples.ontime.R
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.databinding.ActivityInstructorMainBinding
import com.google.android.material.navigation.NavigationBarView.OnItemReselectedListener

class InstructorMainActivity : BaseActivity() {

    lateinit var binding: ActivityInstructorMainBinding
    var mViewModel: InstructorMainViewModel? = null
    private val reselectedListener: OnItemReselectedListener? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInstructorMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initNavigation()
    }


    private fun initNavigation(){
        val navController = Navigation.findNavController(this, R.id.nav_host_fragment_inst)
        NavigationUI.setupWithNavController(binding.bottomNavigationView, navController)
        binding.bottomNavigationView.setOnItemReselectedListener { item ->
            if (reselectedListener != null && item.itemId == binding.bottomNavigationView.selectedItemId) {
                reselectedListener.onNavigationItemReselected(item)
            }
        }
    }

    override
    fun getViewModel(): InstructorMainViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(InstructorMainViewModel::class.java)
        return mViewModel
    }


}