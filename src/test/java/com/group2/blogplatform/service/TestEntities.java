package com.group2.blogplatform.service;

import com.group2.blogplatform.entity.Comment;
import com.group2.blogplatform.entity.Post;
import com.group2.blogplatform.entity.StatusPost;
import com.group2.blogplatform.entity.User;

final class TestEntities {
    private TestEntities() {
    }

    static User user(Long id) {
        User user = new User();
        user.setId(id);
        user.setUsername("user" + id);
        return user;
    }

    static Post post(Long id, StatusPost status) {
        Post post = new Post();
        post.setId(id);
        post.setTitle("Post " + id);
        post.setStatusPost(status);
        return post;
    }

    static Comment comment(Long id) {
        Comment comment = new Comment();
        comment.setId(id);
        return comment;
    }
}
