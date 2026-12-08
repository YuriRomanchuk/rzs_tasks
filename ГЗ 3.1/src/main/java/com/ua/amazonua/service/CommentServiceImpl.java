package com.ua.amazonua.service;

import com.ua.amazonua.domain.Comment;
import com.ua.amazonua.exception.CommentNotFoundException;
import com.ua.amazonua.exception.MovieNotFoundException;
import com.ua.amazonua.repository.MovieRepository;
import com.ua.amazonua.repository.mongo.CommentRepository;
import com.ua.amazonua.web.dto.CommentDto;
import com.ua.amazonua.web.dto.CommentRequest;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final CommentRepository comments;
    private final MovieRepository movies;

    public CommentServiceImpl(CommentRepository comments, MovieRepository movies) {
        this.comments = comments;
        this.movies = movies;
    }

    @Override
    public List<CommentDto> findForMovie(Long movieId) {
        return comments.findByMovieIdOrderByCreatedAtDesc(movieId).stream()
                .map(CommentServiceImpl::toDto)
                .toList();
    }

    @Override
    public CommentDto add(Long movieId, CommentRequest request) {
        movies.findById(movieId)
                .orElseThrow(() -> new MovieNotFoundException(movieId));

        Comment comment = new Comment(null, movieId, request.author(), request.rating(),
                request.text(), Instant.now());
        return toDto(comments.save(comment));
    }

    @Override
    public void delete(String commentId) {
        if (!comments.existsById(commentId)) {
            throw new CommentNotFoundException(commentId);
        }
        comments.deleteById(commentId);
    }

    private static CommentDto toDto(Comment comment) {
        return new CommentDto(comment.getId(), comment.getMovieId(), comment.getAuthor(),
                comment.getRating(), comment.getText(), comment.getCreatedAt());
    }
}
