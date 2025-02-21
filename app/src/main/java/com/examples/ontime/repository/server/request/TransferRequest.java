package com.examples.ontime.repository.server.request;


import com.examples.ontime.repository.server.model.LecturePost;
import com.google.gson.annotations.SerializedName;

import java.util.List;

public class TransferRequest {


    @SerializedName("lecturePostList")
    List<LecturePost> lecturePost;


    public List<LecturePost> getLecturePost() {
        return lecturePost;
    }

    public void setLecturePost(List<LecturePost> lecturePost) {
        this.lecturePost = lecturePost;
    }
}
