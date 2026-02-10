package com.ak.JobList.repository;

import com.ak.JobList.model.Post;

import java.util.List;

public interface SearchRepository {
    List<Post> findByText(String text);
}
