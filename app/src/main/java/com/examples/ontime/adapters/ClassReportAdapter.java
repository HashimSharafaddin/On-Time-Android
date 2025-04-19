package com.examples.ontime.adapters;

import static android.view.View.GONE;
import static android.view.View.VISIBLE;

import android.content.Context;
import android.content.Intent;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.RelativeLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.examples.ontime.R;
import com.examples.ontime.activities.student.classReport.ClassReportActivity;
import com.examples.ontime.activities.student.excuse.AddExcuseActivity;
import com.examples.ontime.repository.server.model.ClassReportModel;
import com.examples.ontime.util.CommonMethods;

import java.util.List;

public class ClassReportAdapter extends RecyclerView.Adapter<ClassReportAdapter.InstructorClassesViewHolder> {
    List<ClassReportModel> classReportModels;
    Context mContext;

    public ClassReportAdapter(List<ClassReportModel> classesList, Context mContext) {
        this.classReportModels = classesList;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public InstructorClassesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_std_class_report, parent, false);
        return new ClassReportAdapter.InstructorClassesViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructorClassesViewHolder holder, int position) {
        ClassReportModel model = classReportModels.get(holder.getAdapterPosition());

        String dayName = CommonMethods.getDayNameForDate(model.getLecDate());

        holder.tvDate.setText(model.getLecDate()+" "+ dayName);

        if (model.getPresent_flag().equalsIgnoreCase("1")){
            holder.ivStatus.setImageResource(R.drawable.icon_present);
            holder.ivStatus.setColorFilter(ContextCompat.getColor(mContext, R.color.green), PorterDuff.Mode.SRC_ATOP);
            holder.indicator.setBackgroundColor(ContextCompat.getColor(mContext, R.color.green));
            holder.rlExcuseLayout.setVisibility(GONE);
            holder.btnAddExcuse.setVisibility(GONE);

        }
        else  if (model.getPresent_flag().equalsIgnoreCase("2"))  { // excuse
            holder.ivStatus.setImageResource(R.drawable.icon_present);
            holder.ivStatus.setColorFilter(ContextCompat.getColor(mContext, R.color.blue1), PorterDuff.Mode.SRC_ATOP);
            holder.indicator.setBackgroundColor(ContextCompat.getColor(mContext, R.color.blue1));
            holder.rlExcuseLayout.setVisibility(GONE);
            holder.btnAddExcuse.setVisibility(GONE);

        }
        else  { // absent
            holder.ivStatus.setImageResource(R.drawable.icon_absent);
            holder.ivStatus.setColorFilter(ContextCompat.getColor(mContext, R.color.red_500), PorterDuff.Mode.SRC_ATOP);
            holder.indicator.setBackgroundColor(ContextCompat.getColor(mContext, R.color.red_500));
            holder.indicator.setBackgroundColor(ContextCompat.getColor(mContext, R.color.red_500));
//            holder.rlExcuseLayout.setVisibility(VISIBLE);

            if (model.getHasExcuseFlag().equalsIgnoreCase("0")){
                holder.btnAddExcuse.setVisibility(VISIBLE);
            } else
                holder.btnAddExcuse.setVisibility(GONE);

        }

        if (model.getHasExcuseFlag().equalsIgnoreCase("1")){
            if (model.getExcuseStatus().equalsIgnoreCase("0"))
                holder.tvExcuseStatus.setText(mContext.getString(R.string.excuse_undr_rev));
            if (model.getExcuseStatus().equalsIgnoreCase("2"))
                holder.tvExcuseStatus.setText(mContext.getString(R.string.excuse_rejected));
        }



        holder.itemView.setOnClickListener(view -> {
            if (model.getPresent_flag().equalsIgnoreCase("0")){
                if (holder.rlExcuseLayout.getVisibility()== GONE){
                    holder.rlExcuseLayout.setVisibility(VISIBLE);
                } else  {
                    holder. rlExcuseLayout.setVisibility(GONE);
                }
            }
        });

        holder.btnAddExcuse.setOnClickListener(view -> {
            Intent intent = new Intent(mContext, AddExcuseActivity.class);
            intent.putExtra("lec_code", model.getLecCode());
            intent.putExtra("c_id", model.getClassId());
            intent.putExtra("subject_code", model.getSubjectCode());
            intent.putExtra("subject_id", model.getSubject_id());
            mContext.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return classReportModels.size();
    }

    static class InstructorClassesViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvExcuseStatus, tvInstName;

        ImageView ivStatus;
        Button btnAddExcuse;
        RelativeLayout rlExcuseLayout;
        View indicator;
        public InstructorClassesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate=  itemView.findViewById(R.id.tvDate);
            ivStatus =  itemView.findViewById(R.id.ivStatus);
            indicator =  itemView.findViewById(R.id.indicator);
            rlExcuseLayout =  itemView.findViewById(R.id.rlExcuseLayout);
            btnAddExcuse =  itemView.findViewById(R.id.btnAddExcuse);
            tvExcuseStatus =  itemView.findViewById(R.id.tvExcuseStatus);

        }
    }



}
