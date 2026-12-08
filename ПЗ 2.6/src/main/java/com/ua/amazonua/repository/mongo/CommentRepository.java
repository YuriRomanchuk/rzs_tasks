package com.ua.amazonua.repository.mongo;

import com.ua.amazonua.domain.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByMovieIdOrderByCreatedAtDesc(Long movieId);
}
