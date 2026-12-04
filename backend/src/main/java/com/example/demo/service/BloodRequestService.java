package com.example.demo.service;

import java.util.List;
import java.util.Objects;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.demo.dto.BloodRequestRequest;
import com.example.demo.dto.BloodRequestResponse;
import com.example.demo.dto.RequestStatusRequest;
import com.example.demo.entity.BloodRequest;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.BloodRequestRepository;

@Service
public class BloodRequestService {

    private final BloodRequestRepository bloodRequestRepository;

    public BloodRequestService(BloodRequestRepository bloodRequestRepository) {
        this.bloodRequestRepository = bloodRequestRepository;
    }

    @Transactional
    public BloodRequestResponse create(BloodRequestRequest request, User actor) {
        requireAuthenticated(actor);
        BloodRequest bloodRequest = new BloodRequest();
        copyRequestDetails(request, bloodRequest);
        bloodRequest.setStatus("PENDING");
        bloodRequest.setOwner(actor);
        return toResponse(bloodRequestRepository.save(bloodRequest));
    }

    @Transactional(readOnly = true)
    public List<BloodRequestResponse> findAll() {
        return bloodRequestRepository.findAll().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public BloodRequestResponse findById(Long id) {
        return toResponse(findEntityById(id));
    }

    @Transactional
    public BloodRequestResponse update(Long id, BloodRequestRequest request, User actor) {
        requireAuthenticated(actor);
        BloodRequest bloodRequest = findEntityById(id);
        requireOwnerOrAdmin(bloodRequest, actor);
        copyRequestDetails(request, bloodRequest);
        return toResponse(bloodRequestRepository.save(bloodRequest));
    }

    @Transactional
    public void delete(Long id, User actor) {
        requireAdmin(actor);
        bloodRequestRepository.delete(findEntityById(id));
    }

    @Transactional
    public BloodRequestResponse updateStatus(Long id, RequestStatusRequest request, User actor) {
        requireAdmin(actor);
        BloodRequest bloodRequest = findEntityById(id);
        bloodRequest.setStatus(request.getStatus());
        return toResponse(bloodRequestRepository.save(bloodRequest));
    }

    private BloodRequest findEntityById(Long id) {
        return bloodRequestRepository.findById(id)
                .orElseThrow(() -> new BloodRequestNotFoundException(id));
    }

    private void copyRequestDetails(BloodRequestRequest request, BloodRequest bloodRequest) {
        bloodRequest.setRequesterName(request.getRequesterName());
        bloodRequest.setBloodGroup(request.getBloodGroup());
        bloodRequest.setUnitsRequired(request.getUnitsRequired());
        bloodRequest.setHospitalName(request.getHospitalName());
        bloodRequest.setCity(request.getCity());
        bloodRequest.setUrgency(request.getUrgency());
        bloodRequest.setRequestedDate(request.getRequestedDate());
    }

    private void requireAuthenticated(User actor) {
        if (actor == null) {
            throw new NotAuthenticatedException();
        }
    }

    private void requireOwnerOrAdmin(BloodRequest bloodRequest, User actor) {
        if (actor.getRole() == Role.ADMIN) {
            return;
        }
        if (bloodRequest.getOwner() == null
                || !Objects.equals(bloodRequest.getOwner().getId(), actor.getId())) {
            throw new AccessDeniedException();
        }
    }

    private void requireAdmin(User actor) {
        requireAuthenticated(actor);
        if (actor.getRole() != Role.ADMIN) {
            throw new AccessDeniedException();
        }
    }

    private BloodRequestResponse toResponse(BloodRequest bloodRequest) {
        BloodRequestResponse response = new BloodRequestResponse();
        response.setId(bloodRequest.getId());
        response.setRequesterName(bloodRequest.getRequesterName());
        response.setBloodGroup(bloodRequest.getBloodGroup());
        response.setUnitsRequired(bloodRequest.getUnitsRequired());
        response.setHospitalName(bloodRequest.getHospitalName());
        response.setCity(bloodRequest.getCity());
        response.setUrgency(bloodRequest.getUrgency());
        response.setStatus(bloodRequest.getStatus());
        response.setRequestedDate(bloodRequest.getRequestedDate());
        if (bloodRequest.getOwner() != null) {
            response.setOwnerEmail(bloodRequest.getOwner().getEmail());
        }
        return response;
    }
}
