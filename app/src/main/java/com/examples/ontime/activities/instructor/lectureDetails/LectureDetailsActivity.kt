package com.examples.ontime.activities.instructor.lectureDetails

import android.os.Bundle
import androidx.core.content.res.ResourcesCompat.*
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.examples.ontime.R
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.activities.instructor.main.InstructorMainViewModel
import com.examples.ontime.adapters.LecturesDetailsAdapter
import com.examples.ontime.databinding.ActivityLectureDetailsBinding
import com.examples.ontime.repository.db.views.LectureDetailsVU
import com.examples.ontime.repository.db.views.LectureResultVU
import com.examples.ontime.util.CommonMethods

class LectureDetailsActivity  : BaseActivity() {

    lateinit var binding: ActivityLectureDetailsBinding
    var mViewModel: InstructorMainViewModel? = null
    var adapter: LecturesDetailsAdapter? = null
    val lecDetailsList : MutableList<LectureDetailsVU> = ArrayList()



    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLectureDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initToolbar()
        initRecyclerView()
        getIntentData()
    }



    override
    fun getViewModel(): InstructorMainViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(InstructorMainViewModel::class.java)
        return mViewModel
    }


    private fun initToolbar() {
        val subject = intent.getStringExtra("subject")

        setSupportActionBar(binding.toolbar)
        supportActionBar!!.setDisplayUseLogoEnabled(false)
        supportActionBar!!.setDisplayShowTitleEnabled(false)
        supportActionBar!!.setDisplayHomeAsUpEnabled(true)
        supportActionBar!!.setDisplayShowHomeEnabled(true)
        supportActionBar!!.title = title
        binding.toolbar.navigationIcon = getDrawable(context.resources, R.drawable.ic_arrow_back, null);
        binding.toolbar.title = subject
        binding.toolbar.setNavigationOnClickListener { finish() }
    }


    private fun getIntentData(){
        val lectureCode = intent.getStringExtra("lec_code")

        getLecResult(lectureCode)
        getLecturesDetailsList(lectureCode)
    }

    private fun initRecyclerView(){
        val linearLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)
        binding.rvStudentsOfLecture.layoutManager = linearLayoutManager
        binding.rvStudentsOfLecture.isNestedScrollingEnabled = false
        adapter = LecturesDetailsAdapter(lecDetailsList, context)
        binding.rvStudentsOfLecture.adapter = adapter
    }



    private fun getLecturesDetailsList(code: String?){
        viewModel!!.getStudentsOfLecture(code).observe(this) { detailsVUList : List<LectureDetailsVU> ? ->
            if (!detailsVUList.isNullOrEmpty()){
                lecDetailsList.clear()
                lecDetailsList.addAll(detailsVUList)
                adapter!!.notifyDataSetChanged()
            }
        }
    }


    private fun getLecResult(code: String?){
        viewModel!!.getResultOfLecture(code).observe(this) { resultVU : LectureResultVU? ->
            if (resultVU!=null){
                val absent: Int = resultVU.studentsCount.toInt() - resultVU.attendedCount.toInt()
                binding.tvDate.text = resultVU.lecDate
                binding.tvDayName.text = CommonMethods.getDayNameForDate(resultVU.lecDate)
                binding.tvAttended.text = resultVU.attendedCount
                binding.tvAbsent.text = absent.toString()

            }
        }
    }




}