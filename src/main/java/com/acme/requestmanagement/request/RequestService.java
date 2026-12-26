package com.acme.requestmanagement.request;

import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import com.acme.requestmanagement.request.exception.InvalidStatusTransitionException;

import jakarta.persistence.EntityNotFoundException;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import static com.acme.requestmanagement.request.RequestStatus.DONE;
import static com.acme.requestmanagement.request.RequestStatus.TODO;

@Service
@Validated
public class RequestService {

    @Autowired
    private RequestRepository requestRepository;

    public List<Request> getAll() {
        return requestRepository.findAll();
    }

    public Request createRequest(@Valid Request request) {
        return requestRepository.save(request);
    }

    @Transactional
    public @Nullable Object updateRequest(Long id, @NotEmpty String updatedTitle, RequestStatus updatedStatus,
            String updatedDescription) {
        Optional<Request> entityToUpdate = requestRepository.findById(id);

        entityToUpdate.ifPresentOrElse(entity -> {
            checkForInvalidStatusTransition(entity.getStatus(), updatedStatus);

            entity.setTitle(updatedTitle);
            entity.setStatus(updatedStatus);
            entity.setDescription(updatedDescription);

        }, () -> {
            throw new EntityNotFoundException();
        });

        return null;
    }

    private void checkForInvalidStatusTransition(RequestStatus currentStatus, RequestStatus newStatus)
            throws InvalidStatusTransitionException {
        if (currentStatus == DONE && newStatus == TODO) {
            throw new InvalidStatusTransitionException("Request that is " + DONE + " cannot be put back in " + TODO);
        }
    }

}
