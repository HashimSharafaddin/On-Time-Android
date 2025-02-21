package com.examples.ontime.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.examples.ontime.R;
import com.examples.ontime.event.ItemListClickEvent;
import com.examples.ontime.repository.db.views.LectureResultVU;
import com.examples.ontime.util.CommonMethods;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

public class LecturesDoneAdapter extends RecyclerView.Adapter<LecturesDoneAdapter.InstructorClassesViewHolder> {
    List<LectureResultVU> lectureResultVUList;
    Context mContext;

    public LecturesDoneAdapter(List<LectureResultVU> lectureResultVUList, Context mContext) {
        this.lectureResultVUList = lectureResultVUList;
        this.mContext = mContext;
    }

    @NonNull
    @Override
    public InstructorClassesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_lecture_done_inst, parent, false);
        return new LecturesDoneAdapter.InstructorClassesViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructorClassesViewHolder holder, int position) {
        LectureResultVU model = lectureResultVUList.get(holder.getAdapterPosition());

        int absent = Integer.parseInt(model.getStudentsCount()) - Integer.parseInt(model.getAttendedCount());

        String dayName = CommonMethods.getDayNameForDate(model.getLecDate());
        holder.tvDate.setText(model.getLecDate());
        holder.tvDayName.setText( dayName);
        holder.tvAbsent.setText(String.valueOf(absent));
        holder.tvAttended.setText(model.getAttendedCount());

    }

    @Override
    public int getItemCount() {
        return lectureResultVUList.size();
    }

    static class InstructorClassesViewHolder extends RecyclerView.ViewHolder {
        TextView tvDate, tvAbsent, tvAttended, tvDayName;

        public InstructorClassesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDate =  itemView.findViewById(R.id.tvDate);
            tvDayName =  itemView.findViewById(R.id.tvDayName);
            tvAbsent =  itemView.findViewById(R.id.tvAbsent);
            tvAttended =  itemView.findViewById(R.id.tvAttended);
            itemView.setOnClickListener(view -> EventBus.getDefault().post(new ItemListClickEvent(getAdapterPosition())));
        }
    }



}
