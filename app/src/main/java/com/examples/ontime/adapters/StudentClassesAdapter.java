package com.examples.ontime.adapters;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.examples.ontime.R;
import com.examples.ontime.activities.student.classReport.ClassReportActivity;
import com.examples.ontime.activities.student.connectToServer.ConnectToServerActivity;
import com.examples.ontime.activities.student.submitAttendance.SubmitAttendanceActivity;
import com.examples.ontime.repository.server.model.StudentClassModel;
import com.examples.ontime.util.CommonMethods;

import java.util.List;

public class StudentClassesAdapter extends RecyclerView.Adapter<StudentClassesAdapter.InstructorClassesViewHolder> {
    List<StudentClassModel> classesList;
    Context mContext;
    int viewType;

    public StudentClassesAdapter(List<StudentClassModel> classesList, Context mContext) {
        this.classesList = classesList;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public InstructorClassesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_student_class, parent, false);
        return new StudentClassesAdapter.InstructorClassesViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructorClassesViewHolder holder, int position) {
        StudentClassModel model = classesList.get(holder.getAdapterPosition());
        holder.tvSubjName.setText(model.getSubjectName() +" ("+model.getSubjectCode()+")");
        holder.tvDays.setText(model.getDays());
        holder.tvClassRoom.setText(model.getClassroomNo());
        holder.tvInstName.setText(model.getInstName());
        holder.tvTime.setText(model.getFromTime());

        if (model.getDays().contains(CommonMethods.getCurrentDayNameShort())){
            holder.btnPresentClass.setVisibility(View.VISIBLE);
        }
        else {
            holder.btnPresentClass.setVisibility(View.GONE);
        }


        holder.btnReportClass.setOnClickListener(view -> {
            // go to student report

            Intent intent = new Intent(mContext, ClassReportActivity.class);
            intent.putExtra("c_id", model.getClassId());
            intent.putExtra("c_subject", model.getSubjectName() +" ("+model.getSubjectCode()+")");
            intent.putExtra("c_instructor", model.getInstName());
            intent.putExtra("c_time", model.getFromTime());
            mContext.startActivity(intent);

        });


        holder.btnPresentClass.setOnClickListener(view -> {
            // go to connect to server

//            Intent intent = new Intent(mContext, ConnectToServerActivity.class);
            Intent intent = new Intent(mContext, SubmitAttendanceActivity.class);
            intent.putExtra("c_id", model.getClassId());
            mContext.startActivity(intent);



        });

    }

    @Override
    public int getItemCount() {
        return classesList.size();
    }

    static class InstructorClassesViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjName, tvDays, tvClassRoom, tvTime, tvInstName;
        LinearLayout btnPresentClass, btnReportClass;
        public InstructorClassesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjName=  itemView.findViewById(R.id.tvSubjName);
            tvDays=  itemView.findViewById(R.id.tvDays);
            tvClassRoom=  itemView.findViewById(R.id.tvClassRoom);
            tvTime =  itemView.findViewById(R.id.tvTime);
            tvInstName =  itemView.findViewById(R.id.tvInstName);
            btnPresentClass =  itemView.findViewById(R.id.btnPresentClass);
            btnReportClass =  itemView.findViewById(R.id.btnReportClass);

        }
    }



}
