package com.examples.ontime.activities.student.classReport

import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.examples.ontime.R
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.activities.student.main.StudentMainViewModel
import com.examples.ontime.adapters.ClassReportAdapter
import com.examples.ontime.databinding.ActivityClassReportBinding
import com.examples.ontime.repository.server.consumer.RequestObject
import com.examples.ontime.repository.server.consumer.WebServiceConnection
import com.examples.ontime.repository.server.model.ClassReportModel
import com.examples.ontime.repository.server.response.ResponseObject
import com.examples.ontime.util.SharedPreferenceHelper

class ClassReportActivity  : BaseActivity() {
    lateinit var binding: ActivityClassReportBinding
    var mViewModel: StudentMainViewModel? = null
    var classId : String =""
    var adapter: ClassReportAdapter? = null
    val classReportList : MutableList<ClassReportModel> = ArrayList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityClassReportBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initToolbar(getString(R.string.report_att))
        initRecyclerView()
        observeData()
        getIntentData()

    }

    override
    fun getViewModel(): StudentMainViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(StudentMainViewModel::class.java)
        return mViewModel
    }


    private fun initToolbar(title: String?) {
        setSupportActionBar(binding.toolbar)
        supportActionBar!!.setDisplayUseLogoEnabled(false)
        supportActionBar!!.setDisplayShowTitleEnabled(false)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        supportActionBar!!.setDisplayShowHomeEnabled(true)
        supportActionBar!!.title = title
        binding.toolbar.navigationIcon = ResourcesCompat.getDrawable(context.resources, R.drawable.ic_arrow_back, null);
        binding.toolbar.title = title
        binding.toolbar.setNavigationOnClickListener { finish() }
    }



    private fun getIntentData(){
        classId = intent.getStringExtra("c_id")!!
        val subject = intent.getStringExtra("c_subject")!!
        val instructor = intent.getStringExtra("c_instructor")!!
        val time = intent.getStringExtra("c_time")!!
        binding.tvSubjName.text = subject
        binding.tvInstName.text = instructor
        binding.tvTime.text = time

        getLectures()
    }

    private fun initRecyclerView(){
        val linearLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)

        binding.rvStudentLectures.layoutManager = linearLayoutManager
        binding.rvStudentLectures.isNestedScrollingEnabled = false
        adapter = ClassReportAdapter(classReportList, context)
        binding.rvStudentLectures.adapter = adapter

    }




    private fun getLectures() {
        val sId = SharedPreferenceHelper.getSharedPreferenceString(this, SharedPreferenceHelper.studentID,"")
        getDataFromServer(classId,sId)
    }




    private fun getDataFromServer(classId:String, studentId:String){


        ShowProgress(getString(R.string.report_att),getString(R.string.please_wait), context)
        val requestObjectItem = RequestObject()
        requestObjectItem.requestCode = WebServiceConnection.getClassesReportForStudents
        requestObjectItem.studentID = studentId
        requestObjectItem.classID = classId
        mViewModel!!.request(requestObjectItem, mViewModel!!.classReportListDataMLD)

    }



    private fun observeData(){
        mViewModel!!.classReportListDataMLD.observe(this) { responseObject: ResponseObject ->
            HideProgress()
            if (responseObject.result.errorNumber == 0 && (responseObject.data != null)) {
                if (!responseObject.data.classReportList.isNullOrEmpty()) {
                    classReportList.clear()
                    classReportList.addAll(responseObject.data.classReportList)
                    adapter!!.notifyDataSetChanged()
                }
            }
            else {
                Toast.makeText(context, responseObject.result.errorMessage , Toast.LENGTH_SHORT).show()
            }
        }

    }


}