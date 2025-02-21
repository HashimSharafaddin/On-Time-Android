package com.examples.ontime.activities.instructor.takeAttendance

import android.content.Intent
import android.os.Bundle
import androidx.lifecycle.ViewModelProvider
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.activities.instructor.main.InstructorMainActivity
import com.examples.ontime.databinding.ActivityAttendanceResultBinding
import com.examples.ontime.repository.db.views.LectureResultVU

class AttendanceResultActivity : BaseActivity() {

    lateinit var binding: ActivityAttendanceResultBinding
    var mViewModel: TakeAttendanceViewModel? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAttendanceResultBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initListeners()
        getIntentData()
    }


    override
    fun getViewModel(): TakeAttendanceViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(TakeAttendanceViewModel::class.java)
        return mViewModel
    }

    private fun getIntentData(){
        val lectureCode = intent.getStringExtra("lec_code")
        viewModel!!.getResultOfLecture(lectureCode).observe(this) { lectureResult : LectureResultVU? ->
            if (lectureResult!=null){
                initViews(lectureResult)
            }
        }
    }



    private fun initViews(lectureResultVU: LectureResultVU){
        binding.tvStudentsCount.text = lectureResultVU.studentsCount
        binding.tvAttendCount.text = lectureResultVU.attendedCount

        val absent: Int = lectureResultVU.studentsCount.toInt() - lectureResultVU.attendedCount.toInt()
        binding.tvAbsentCount.text = absent.toString()

    }

    private fun initListeners(){

        binding.btnOk.setOnClickListener{
            finish()
            val intent = Intent(this, InstructorMainActivity::class.java)
            startActivity(intent)
        }

    }





}