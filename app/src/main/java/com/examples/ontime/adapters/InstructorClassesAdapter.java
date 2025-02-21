package com.examples.ontime.adapters;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import com.examples.ontime.R;
import com.examples.ontime.event.ItemListClickEvent;
import com.examples.ontime.repository.db.tables.InstructorClasses;

import org.greenrobot.eventbus.EventBus;

import java.util.List;

public class InstructorClassesAdapter extends RecyclerView.Adapter<InstructorClassesAdapter.InstructorClassesViewHolder> {
    List<InstructorClasses> classesList;
    Context mContext;
    int viewType;

    public InstructorClassesAdapter(List<InstructorClasses> classesList, Context mContext, int viewType) {
        this.classesList = classesList;
        this.mContext = mContext;
        this.viewType = viewType;
    }

    @NonNull
    @Override
    public InstructorClassesViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_instructor_class, parent, false);
        return new InstructorClassesAdapter.InstructorClassesViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull InstructorClassesViewHolder holder, int position) {
        InstructorClasses model = classesList.get(holder.getAdapterPosition());
        holder.tvSubjName.setText(model.getSubjectName() +" ("+model.getSubjectCode()+")");
        holder.tvDays.setText(model.getDays());
        holder.tvClassRoom.setText(model.getClassroomNo());
        holder.tvTime.setText(model.getFromTime());
    }

    @Override
    public int getItemCount() {
        return classesList.size();
    }

    static class InstructorClassesViewHolder extends RecyclerView.ViewHolder {
        TextView tvSubjName, tvDays, tvClassRoom, tvTime;
        LinearLayout llHorizontal;
        public InstructorClassesViewHolder(@NonNull View itemView) {
            super(itemView);
            tvSubjName=  itemView.findViewById(R.id.tvSubjName);
            tvDays=  itemView.findViewById(R.id.tvDays);
            tvClassRoom=  itemView.findViewById(R.id.tvClassRoom);
            tvTime =  itemView.findViewById(R.id.tvTime);
//            spaceView=  itemView.findViewById(R.id.spaceView);
//            checkBox=  itemView.findViewById(R.id.checkBox);
//            llHorizontal=  itemView.findViewById(R.id.llHorizontal);
//

            itemView.setOnClickListener(view -> EventBus.getDefault().post(new ItemListClickEvent(getAdapterPosition())));


        }
    }



}
