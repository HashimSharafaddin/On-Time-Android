package com.examples.ontime.adapters;

import android.content.Context;
import android.graphics.PorterDuff;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.examples.ontime.R;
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

        }
        else  {
            holder.ivStatus.setImageResource(R.drawable.icon_absent);
            holder.ivStatus.setColorFilter(ContextCompat.getColor(mContext, R.color.red_500), PorterDuff.Mode.SRC_ATOP);
            holder.indicator.setBackgroundColor(ContextCompat.getColor(mContext, R.color.red_500));
        }

    }

    @Override
    public int getItemCount() {
        return classReportModels.size();
    }

    static class InstructorClassesViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvDays, tvClassRoom, tvTime, tvInstName;

        ImageView ivStatus;
        View indicator;
        public InstructorClassesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate=  itemView.findViewById(R.id.tvDate);
            ivStatus =  itemView.findViewById(R.id.ivStatus);
            indicator =  itemView.findViewById(R.id.indicator);




        }
    }



}
