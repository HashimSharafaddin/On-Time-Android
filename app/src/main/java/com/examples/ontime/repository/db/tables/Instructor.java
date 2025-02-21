package com.examples.ontime.repository.db.tables;

import androidx.annotation.NonNull;
import androidx.room.Entity;

import com.google.gson.annotations.SerializedName;

@Entity(tableName = "Instructor", primaryKeys = {"instructorId"})
public class Instructor {


    @SerializedName("id")
    @NonNull
    String instructorId;

    @SerializedName("name")
    String instructorName;

    @SerializedName("email")
    String instructorEmail;


    @NonNull
    public String getInstructorId() {
        return instructorId;
    }

    public void setInstructorId(@NonNull String instructorId) {
        this.instructorId = instructorId;
    }

    public String getInstructorName() {
        return instructorName;
    }

    public void setInstructorName(String instructorName) {
        this.instructorName = instructorName;
    }

    public String getInstructorEmail() {
        return instructorEmail;
    }

    public void setInstructorEmail(String instructorEmail) {
        this.instructorEmail = instructorEmail;
    }
}
