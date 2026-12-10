package com.driveeasy.crfms.service;
import com.driveeasy.crfms.dto.*;
import com.driveeasy.crfms.dto.AuthDtos.*;
import com.driveeasy.crfms.dto.BookingDtos.*;
import com.driveeasy.crfms.dto.FleetDtos.*;
import com.driveeasy.crfms.dto.OpsDtos.*;
import com.driveeasy.crfms.entity.*;
import com.driveeasy.crfms.exception.*;
import com.driveeasy.crfms.repository.*;
import com.driveeasy.crfms.security.AppPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import java.math.*;
import java.time.*;
import java.util.*;

@Service @RequiredArgsConstructor
public class NotificationService {
    private final NotificationRepository repo;
    private final UserRepository users;

    /** Creates an in-app notification; a non-null refKey makes it idempotent per user (used by scheduled reminders). */
    @Transactional
    public void send(User u, String type, String message, String refKey) {
        if (refKey != null && repo.existsByUserIdAndRefKey(u.getId(), refKey)) return;
        Notification n = new Notification();
        n.setUser(u); n.setType(type); n.setMessage(message); n.setRefKey(refKey);
        repo.save(n);
    }
    public void send(User u, String type, String message) { send(u, type, message, null); }

    @Transactional
    public void sendToRole(Role role, String type, String message, String refKey) {
        for (User u : users.findAll()) if (u.getRole() == role && u.isActive()) send(u, type, message, refKey);
    }

    @Transactional(readOnly = true)
    public List<NotificationDto> list(Long userId) {
        return repo.findTop50ByUserIdOrderByCreatedAtDesc(userId).stream().map(NotificationDto::from).toList();
    }

    @Transactional
    public NotificationDto markRead(Long id, Long userId) {
        Notification n = repo.findById(id).filter(x -> x.getUser().getId().equals(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Notification not found"));
        n.setRead(true);
        return NotificationDto.from(repo.save(n));
    }
}
