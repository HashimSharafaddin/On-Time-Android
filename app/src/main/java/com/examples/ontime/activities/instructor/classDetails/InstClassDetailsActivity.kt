package com.examples.ontime.activities.instructor.classDetails

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.core.content.res.ResourcesCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.examples.ontime.R
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.activities.instructor.lectureDetails.LectureDetailsActivity
import com.examples.ontime.activities.instructor.main.InstructorMainViewModel
import com.examples.ontime.activities.instructor.takeAttendance.TakeAttendanceActivity
import com.examples.ontime.adapters.LecturesDoneAdapter
import com.examples.ontime.databinding.ActivityInstClassDetailsBinding
import com.examples.ontime.event.ItemListClickEvent
import com.examples.ontime.repository.db.tables.InstructorClasses
import com.examples.ontime.repository.db.views.LectureResultVU
import com.examples.ontime.util.CommonMethods
import org.greenrobot.eventbus.EventBus
import org.greenrobot.eventbus.Subscribe

class InstClassDetailsActivity : BaseActivity() {
    lateinit var binding: ActivityInstClassDetailsBinding
    var mViewModel: InstructorMainViewModel? = null
    var classId : String =""
    var adapter: LecturesDoneAdapter? = null
    val lecResultList : MutableList<LectureResultVU> = ArrayList()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityInstClassDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        initToolbar(getString(R.string.class_inf))
        initRecyclerView()
        getIntentData()
        initListeners()
    }

    override
    fun getViewModel(): InstructorMainViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(InstructorMainViewModel::class.java)
        return mViewModel
    }


    fun initToolbar(title: String?) {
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
        classId = intent.getStringExtra("class_id")!!
        getDetailsOfClass(classId)
        getLecturesList(classId)
    }

    private fun initRecyclerView(){
        val linearLayoutManager = LinearLayoutManager(this, RecyclerView.VERTICAL, false)

        binding.rvLecturesDone.layoutManager = linearLayoutManager
        binding.rvLecturesDone.isNestedScrollingEnabled = false
        adapter = LecturesDoneAdapter(lecResultList, context)
        binding.rvLecturesDone.adapter = adapter

    }


    private fun getDetailsOfClass(id: String?){
        viewModel!!.getClassDetails(id).observe(this) { details : InstructorClasses? ->
            if (details!=null){
                if (details.days.contains(CommonMethods.getCurrentDayNameShort())){
                    binding.btnGoToAttendanceScreen.visibility = View.VISIBLE
                }
                else {
                    binding.btnGoToAttendanceScreen.visibility = View.INVISIBLE
                }

                binding.tvSubjName.text = details.subjectName
                binding.tvDays.text = details.days
                binding.tvTime.text = details.fromTime
                binding.tvClassRoom.text = details.classroomNo
                binding.tvStudentsCount.text = details.studentsCount
            }
        }
    }

    private fun getLecturesList(id: String?){
        viewModel!!.getLecturesOfClass(id).observe(this) { results : List<LectureResultVU> ? ->
            if (!results.isNullOrEmpty()){
                lecResultList.clear()
                lecResultList.addAll(results)
                adapter!!.notifyDataSetChanged()
            }
        }
    }



    private fun initListeners(){
        binding.btnGoToAttendanceScreen.setOnClickListener {
            val intent = Intent(this, TakeAttendanceActivity::class.java)
            intent.putExtra("class_id", classId)
            startActivity(intent)
        }
    }


    @Subscribe
    fun onClassClickEvent(event: ItemListClickEvent) {
        val model: LectureResultVU = lecResultList[event.adapterPosition]
        val intent = Intent(this, LectureDetailsActivity::class.java)
        intent.putExtra("subject", "${model.subjectName}-${model.subjectCode}")
        intent.putExtra("lec_code", model.lecCode)
        startActivity(intent)
    }


    override
    fun onStart() {
        super.onStart()
        if (!EventBus.getDefault().isRegistered(this)) EventBus.getDefault().register(this)
    }

    override
    fun onStop() {
        if (EventBus.getDefault().isRegistered(this)) {
            EventBus.getDefault().unregister(this)
        }
        super.onStop()
    }



}