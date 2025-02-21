package com.examples.ontime.activities.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import androidx.appcompat.app.AppCompatActivity;
import com.examples.ontime.R;
import com.examples.ontime.activities.auth.instructor.LoginFacultyActivity;
import com.examples.ontime.activities.auth.student.LoginStudentActivity;

public class LoginOptionsActivity extends AppCompatActivity {

    Button btn_login_to_faculty, btn_login_to_student;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        btn_login_to_faculty = findViewById(R.id.btn_login_to_faculty);
        btn_login_to_student = findViewById(R.id.btn_login_to_student);

        btn_login_to_student.setOnClickListener(view -> startActivity(new Intent(getApplicationContext(), LoginStudentActivity.class)));

        btn_login_to_faculty.setOnClickListener(view -> startActivity(new Intent(getApplicationContext(), LoginFacultyActivity.class)));
    }
}