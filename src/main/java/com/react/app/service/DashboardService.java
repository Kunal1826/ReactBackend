package com.react.app.service;

import com.react.app.entity.User;
import com.react.app.exception.ResourceNotFoundException;
import com.react.app.repository.IssueRepository;
import com.react.app.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DashboardService {

    private final IssueRepository issueRepository;
    private final UserRepository userRepository;

    public Map<String, Long> getUserStats() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        User me = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Map<String, Long> stats = new HashMap<>();
        stats.put("open",        issueRepository.countByReporterIdAndStatus(me.getId(), "OPEN"));
        stats.put("inProgress",  issueRepository.countByReporterIdAndStatus(me.getId(), "IN_PROGRESS"));
        stats.put("resolved",    issueRepository.countByReporterIdAndStatus(me.getId(), "RESOLVED"));
        stats.put("closed",      issueRepository.countByReporterIdAndStatus(me.getId(), "CLOSED"));
        return stats;
    }

    public Map<String, Long> getAdminStats() {
        Map<String, Long> stats = new HashMap<>();
        stats.put("total",      issueRepository.count());
        stats.put("open",       issueRepository.countByStatus("OPEN"));
        stats.put("inProgress", issueRepository.countByStatus("IN_PROGRESS"));
        stats.put("resolved",   issueRepository.countByStatus("RESOLVED"));
        stats.put("closed",     issueRepository.countByStatus("CLOSED"));
        return stats;
    }
}
