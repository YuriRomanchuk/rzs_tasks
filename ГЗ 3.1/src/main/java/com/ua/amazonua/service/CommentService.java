package com.ua.amazonua.service;

import com.ua.amazonua.web.dto.CommentDto;
import com.ua.amazonua.web.dto.CommentRequest;

import java.util.List;

public interface CommentService {

    List<CommentDto> findForMovie(Long movieId);

    CommentDto add(Long movieId, CommentRequest request);

    void delete(String commentId);
}
