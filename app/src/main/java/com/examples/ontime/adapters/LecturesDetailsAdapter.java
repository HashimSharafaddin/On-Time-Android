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
import com.examples.ontime.repository.db.views.LectureDetailsVU;

import java.util.List;

public class LecturesDetailsAdapter extends RecyclerView.Adapter<LecturesDetailsAdapter.InstructorClassesViewHolder> {
    List<LectureDetailsVU> lectureResultVUList;
    Context mContext;

    public LecturesDetailsAdapter(List<LectureDetailsVU> lectureResultVUList, Context mContext) {
        this.lectureResultVUList = lectureResultVUList;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public InstructorClassesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lecture_details_inst, parent, false);
        return new LecturesDetailsAdapter.InstructorClassesViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructorClassesViewHolder holder, int position) {
        LectureDetailsVU model = lectureResultVUList.get(holder.getAdapterPosition());

        holder.tvStdName.setText(model.getStudentName());
        holder.tvAcademicNo.setText(model.getStudentAcademicNo());


        if (model.getAttendStatusFlag().equalsIgnoreCase("1")){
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
        return lectureResultVUList.size();
    }

    static class InstructorClassesViewHolder extends RecyclerView.ViewHolder {
        TextView tvStdName, tvAcademicNo;
        ImageView ivStatus;
        View indicator;

        public InstructorClassesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvStdName =  itemView.findViewById(R.id.tvStdName);
            tvAcademicNo =  itemView.findViewById(R.id.tvAcademicNo);
            ivStatus =  itemView.findViewById(R.id.ivStatus);
            indicator =  itemView.findViewById(R.id.indicator);
        }
    }



}
