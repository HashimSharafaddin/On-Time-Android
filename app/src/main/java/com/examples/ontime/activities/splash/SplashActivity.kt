package com.examples.ontime.activities.splash

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import androidx.lifecycle.ViewModelProvider
import com.examples.ontime.R
import com.examples.ontime.activities.auth.LoginOptionsActivity
import com.examples.ontime.activities.student.connectToServer.ConnectToServerActivity
import com.examples.ontime.activities.base.BaseActivity
import com.examples.ontime.activities.base.BaseViewModel
import com.examples.ontime.activities.instructor.main.InstructorMainActivity
import com.examples.ontime.activities.student.main.StudentMainActivity
import com.examples.ontime.util.SharedPreferenceHelper

class SplashActivity : BaseActivity() {


    var mViewModel: BaseViewModel? = null


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash)
        getInstructorData()

        val handler = Handler()
        handler.postDelayed({
            goToNextScreen()
        }, 1500)
    }


    override
    fun getViewModel(): BaseViewModel? {
        mViewModel = ViewModelProvider.AndroidViewModelFactory.getInstance(this.application).create(BaseViewModel::class.java)
        return mViewModel
    }



    private fun goToNextScreen(){
        val isStudentLoggedIn = SharedPreferenceHelper.getSharedPreferenceBoolean(context, SharedPreferenceHelper.isStudentLoggedIn, false)
        val isInstructorLoggedIn = SharedPreferenceHelper.getSharedPreferenceBoolean(context, SharedPreferenceHelper.isInstructorLoggedIn, false)


//        startActivity(Intent(applicationContext, ConnectToServerActivity::class.java))


        if (isInstructorLoggedIn){
//            startActivity(Intent(applicationContext, ConnectToServerActivity::class.java))
            startActivity(Intent(applicationContext, InstructorMainActivity::class.java))
        }
        else if (isStudentLoggedIn){
            startActivity(Intent(applicationContext, StudentMainActivity::class.java))
        }
        else {
            startActivity(Intent(applicationContext, LoginOptionsActivity::class.java))
//            startActivity(Intent(applicationContext, ConnectToServerActivity::class.java))

        }

        finish()

    }

}