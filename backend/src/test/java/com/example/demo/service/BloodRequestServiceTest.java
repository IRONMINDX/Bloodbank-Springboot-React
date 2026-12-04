package com.example.demo.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.lang.reflect.Field;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.demo.dto.BloodRequestRequest;
import com.example.demo.dto.BloodRequestResponse;
import com.example.demo.dto.RequestStatusRequest;
import com.example.demo.entity.BloodRequest;
import com.example.demo.entity.Role;
import com.example.demo.entity.User;
import com.example.demo.repository.BloodRequestRepository;

@ExtendWith(MockitoExtension.class)
class BloodRequestServiceTest {

    @Mock
    private BloodRequestRepository bloodRequestRepository;

    private BloodRequestService bloodRequestService;
    private User user;
    private User otherUser;
    private User admin;

    @BeforeEach
    void setUp() {
        bloodRequestService = new BloodRequestService(bloodRequestRepository);
        user = user(1L, Role.USER, "user@example.com");
        otherUser = user(2L, Role.USER, "other@example.com");
        admin = user(3L, Role.ADMIN, "admin@example.com");
    }

    @Test
    void userCanCreateRequestAndBecomesOwner() {
        when(bloodRequestRepository.save(any(BloodRequest.class))).thenAnswer(invocation ->
                invocation.getArgument(0));

        BloodRequestResponse response = bloodRequestService.create(validRequest(), user);

        assertEquals("PENDING", response.getStatus());
        assertEquals(user.getEmail(), response.getOwnerEmail());
        verify(bloodRequestRepository).save(any(BloodRequest.class));
    }

    @Test
    void userCanEditOwnRequest() {
        BloodRequest existing = requestOwnedBy(user);
        when(bloodRequestRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bloodRequestRepository.save(existing)).thenReturn(existing);

        BloodRequestRequest request = validRequest();
        request.setCity("Indore");
        BloodRequestResponse response = bloodRequestService.update(1L, request, user);

        assertEquals("Indore", response.getCity());
    }

    @Test
    void userCannotEditAnotherUsersRequest() {
        when(bloodRequestRepository.findById(1L)).thenReturn(Optional.of(requestOwnedBy(otherUser)));

        assertThrows(AccessDeniedException.class,
                () -> bloodRequestService.update(1L, validRequest(), user));
    }

    @Test
    void userCannotDeleteRequest() {
        assertThrows(AccessDeniedException.class, () -> bloodRequestService.delete(1L, user));
    }

    @Test
    void adminCanEditAnyRequest() {
        BloodRequest existing = requestOwnedBy(user);
        when(bloodRequestRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bloodRequestRepository.save(existing)).thenReturn(existing);

        BloodRequestRequest request = validRequest();
        request.setCity("Indore");
        BloodRequestResponse response = bloodRequestService.update(1L, request, admin);

        assertEquals("Indore", response.getCity());
    }

    @Test
    void adminCanDeleteAnyRequest() {
        BloodRequest existing = requestOwnedBy(user);
        when(bloodRequestRepository.findById(1L)).thenReturn(Optional.of(existing));

        bloodRequestService.delete(1L, admin);

        verify(bloodRequestRepository).delete(existing);
    }

    @Test
    void adminCanApproveAndRejectRequests() {
        BloodRequest existing = requestOwnedBy(user);
        when(bloodRequestRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(bloodRequestRepository.save(existing)).thenReturn(existing);

        RequestStatusRequest approve = new RequestStatusRequest();
        approve.setStatus("APPROVED");
        assertEquals("APPROVED", bloodRequestService.updateStatus(1L, approve, admin).getStatus());

        RequestStatusRequest reject = new RequestStatusRequest();
        reject.setStatus("REJECTED");
        assertEquals("REJECTED", bloodRequestService.updateStatus(1L, reject, admin).getStatus());
    }

    @Test
    void userCannotApproveOrRejectRequests() {
        RequestStatusRequest request = new RequestStatusRequest();
        request.setStatus("APPROVED");

        assertThrows(AccessDeniedException.class,
                () -> bloodRequestService.updateStatus(1L, request, user));
    }

    @Test
    void publicReadsReturnRequests() {
        when(bloodRequestRepository.findAll()).thenReturn(List.of(requestOwnedBy(user)));

        assertEquals(1, bloodRequestService.findAll().size());
    }

    @Test
    void unauthenticatedUsersCannotCreateRequests() {
        assertThrows(NotAuthenticatedException.class, () -> bloodRequestService.create(validRequest(), null));
    }

    @Test
    void missingRequestThrowsNotFoundException() {
        when(bloodRequestRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(BloodRequestNotFoundException.class, () -> bloodRequestService.findById(99L));
    }

    private BloodRequest requestOwnedBy(User owner) {
        BloodRequest request = new BloodRequest();
        request.setOwner(owner);
        request.setStatus("PENDING");
        return request;
    }

    private User user(Long id, Role role, String email) {
        User user = new User();
        setId(user, id);
        user.setRole(role);
        user.setEmail(email);
        return user;
    }

    private void setId(User user, Long id) {
        try {
            Field field = User.class.getDeclaredField("id");
            field.setAccessible(true);
            field.set(user, id);
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException(exception);
        }
    }

    private BloodRequestRequest validRequest() {
        BloodRequestRequest request = new BloodRequestRequest();
        request.setRequesterName("Priya Sharma");
        request.setBloodGroup("A+");
        request.setUnitsRequired(2);
        request.setHospitalName("Central Hospital");
        request.setCity("Bhopal");
        request.setUrgency("High");
        request.setStatus("APPROVED");
        request.setRequestedDate(LocalDate.now());
        return request;
    }
}
