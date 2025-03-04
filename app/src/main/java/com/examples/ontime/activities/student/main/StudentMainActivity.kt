package com.examples.ontime.activities.student.main

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.ActionBarDrawerToggle
import androidx.core.view.GravityCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.examples.ontime.R
import com.examples.ontime.activities.auth.LoginOptionsActivity
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.adapters.StudentClassesAdapter
import com.examples.ontime.databinding.ActivityStudentMainBinding
import com.examples.ontime.repository.server.consumer.RequestObject
import com.examples.ontime.repository.server.consumer.WebServiceConnection
import com.examples.ontime.repository.server.model.StudentClassModel
import com.examples.ontime.repository.server.response.ResponseObject
import com.examples.ontime.util.CommonMethods
import com.examples.ontime.util.SharedPreferenceHelper
import com.examples.ontime.util.SharedPreferenceHelper.studentAcademicNo
import com.examples.ontime.util.SharedPreferenceHelper.studentID
import com.examples.ontime.util.SharedPreferenceHelper.studentName
import com.google.android.material.tabs.TabLayout
import com.google.android.material.tabs.TabLayout.OnTabSelectedListener


class StudentMainActivity : BaseActivity() {

    lateinit var binding: ActivityStudentMainBinding
    var sViewModel: StudentMainViewModel? = null
    val allClassesModelList : MutableList<StudentClassModel> = ArrayList()
    val classesModeList : MutableList<StudentClassModel> = ArrayList()
    val todayClassesModelList : MutableList<StudentClassModel> = ArrayList()
    var adapter: StudentClassesAdapter? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initToolbar(getString(R.string.classes))
        initDrawer()
        setTabListener()
        initRecyclerView()
        observeData()
        getClasses()
    }

    override
    fun getViewModel(): StudentMainViewModel? {
        sViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(StudentMainViewModel::class.java)
        return sViewModel
    }


    private fun initToolbar(title: String?) {
        setSupportActionBar(binding.drawerToolbar)
        supportActionBar!!.setDisplayUseLogoEnabled(false)
        supportActionBar!!.setDisplayShowTitleEnabled(false)
        supportActionBar!!.setDisplayHomeAsUpEnabled(false)
        supportActionBar!!.setDisplayShowHomeEnabled(false)
        supportActionBar!!.title = title
        binding.drawerToolbar.title = title
    }




    private fun initDrawer() {
        val actionBarDrawerToggle = ActionBarDrawerToggle(this,
            binding.drawerLayout, binding.drawerToolbar,
            R.string.navigation_drawer_open, R.string.navigation_drawer_close)

        val header: View = binding.navView.getHeaderView(0)
        val tvName = header.findViewById<TextView>(R.id.tvUsername)
        val tvAcademicNo = header.findViewById<TextView>(R.id.tvAcademicNo)
        val btnLogOut = header.findViewById<TextView>(R.id.btnLogOut)

        val name = SharedPreferenceHelper.getSharedPreferenceString(this, studentName,"")
        val acNumber = SharedPreferenceHelper.getSharedPreferenceString(this, studentAcademicNo,"")

        tvName.text = name
        tvAcademicNo.text = acNumber

        btnLogOut.setOnClickListener {
            SharedPreferenceHelper.logoutStudent(context)
            finish()
            startActivity(Intent(applicationContext, LoginOptionsActivity::class.java))
        }

        binding.drawerLayout.addDrawerListener(actionBarDrawerToggle)
        actionBarDrawerToggle.isDrawerIndicatorEnabled = false
        actionBarDrawerToggle.setHomeAsUpIndicator(R.drawable.ic_menu);
        actionBarDrawerToggle.syncState()
        actionBarDrawerToggle.toolbarNavigationClickListener = View.OnClickListener {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }
        binding.navView.setNavigationItemSelectedListener { false }
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.home -> {
                binding.drawerLayout.openDrawer(GravityCompat.START)
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }




    private fun setTabListener() {
        binding.switchClasses.addOnTabSelectedListener(object : OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                getClasses()
                when (tab.position) {
                    0 -> {
                        classesModeList.clear()
                        classesModeList.addAll(todayClassesModelList)
                        adapter!!.notifyDataSetChanged()
                    }
                    1 -> {
                        classesModeList.clear()
                        classesModeList.addAll(allClassesModelList)
                        adapter!!.notifyDataSetChanged()
                    }
                }
            }
            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })
    }



    private fun initRecyclerView(){
        val linearLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        binding.rvClassesForStudent.layoutManager = linearLayoutManager
        binding.rvClassesForStudent.isNestedScrollingEnabled = false
        adapter = StudentClassesAdapter(classesModeList, context)
        binding.rvClassesForStudent.adapter = adapter
    }


    private fun getClasses() {
        val sId = SharedPreferenceHelper.getSharedPreferenceString(this,studentID,"")
        getClassesFromServer(sId)
    }


    private fun getClassesFromServer(id: String){
//        ShowProgress(getString(R.string.classes), getString(R.string.please_wait), context)

        binding.progressParr.visibility = View.VISIBLE
        val requestObjectItem = RequestObject()
        requestObjectItem.requestCode = WebServiceConnection.getClassesForStudents
        requestObjectItem.studentID = id
        sViewModel!!.request(requestObjectItem, sViewModel!!.classesOfStudentListDataMLD)
    }


    private fun observeData(){
        sViewModel!!.classesOfStudentListDataMLD.observe(this) { responseObject: ResponseObject ->
//            HideProgress()
            binding.progressParr.visibility = View.GONE

            if (responseObject.result.errorNumber == 0 && (responseObject.data != null)) {
                if (!responseObject.data.studentRegisteredClassesList.isNullOrEmpty()) {
                    allClassesModelList.clear()
                    allClassesModelList.addAll(responseObject.data.studentRegisteredClassesList)
                    filterTodayClasses()
                }
            }
            else {
                Toast.makeText(context, responseObject.result.errorMessage , Toast.LENGTH_SHORT).show()
            }
        }
    }


    fun filterTodayClasses(){
        todayClassesModelList.clear()
        for (model in allClassesModelList) {
            if (model.days.contains(CommonMethods.getCurrentDayNameShort())){
                todayClassesModelList.add(model)
            }
        }


        if (binding.switchClasses.selectedTabPosition==0){
            classesModeList.clear()
            classesModeList.addAll(todayClassesModelList)
        }
        else {
            classesModeList.clear()
            classesModeList.addAll(allClassesModelList)
        }

        adapter!!.notifyDataSetChanged()

    }

}