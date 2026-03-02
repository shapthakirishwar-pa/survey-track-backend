package com.pod2.isfcs.service;

import com.pod2.isfcs.dto.response.ResponseDTO;
import com.pod2.isfcs.dto.response.PaginationResponse;
import com.pod2.isfcs.dto.request.ResponseRequestDTO;
import com.pod2.isfcs.entity.Response;
import com.pod2.isfcs.entity.User;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public interface ResponseService {
    ResponseDTO submitResponse(Long surveyId, ResponseRequestDTO request, User currentUser);
    List<ResponseDTO> getResponsesBySurveyId(Long surveyId);

    boolean isSubmissionValid(Response response);

    @Transactional
    void deleteResponse(Long responseId);

    // Pagination-enabled methods
    PaginationResponse<ResponseDTO> getResponsesBySurveyIdPaginated(Long surveyId, Pageable pageable);
    PaginationResponse<ResponseDTO> getResponsesByUserIdPaginated(Long userId, Pageable pageable);
}
