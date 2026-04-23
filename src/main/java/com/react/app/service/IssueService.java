package com.react.app.service;

import com.react.app.dto.CreateIssueRequest;
import com.react.app.dto.IssueResponse;
import com.react.app.dto.UpdateStatusRequest;
import com.react.app.entity.*;
import com.react.app.exception.ResourceNotFoundException;
import com.react.app.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Year;
import java.util.List;

@Service
@RequiredArgsConstructor
public class IssueService {

    private final IssueRepository issueRepository;
    private final CategoryRepository categoryRepository;
    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final EmailService emailService;

    // ---------- CREATE ----------
    @Transactional
    public IssueResponse createIssue(CreateIssueRequest req) {
        User reporter = getCurrentUser();

        Category category = categoryRepository.findById(req.getCategoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        Location location = locationRepository.findById(req.getLocationId())
                .orElseThrow(() -> new ResourceNotFoundException("Location not found"));

        // Auto-allocation: the department is derived from the category automatically.
        // No manual assignment needed - the email goes to the category's department.

        Issue issue = Issue.builder()
                .ticketNumber(generateTicketNumber())
                .title(req.getTitle())
                .description(req.getDescription())
                .category(category)
                .reporter(reporter)
                .location(location)
                .status("OPEN")
                .build();

        issue = issueRepository.save(issue);
        emailService.sendIssueCreated(issue);
        return IssueResponse.from(issue);
    }

    // ---------- READ ----------
    // @Transactional(readOnly=true) keeps the JPA session open while we map
    // entity -> DTO. Without it, calling issue.getCategory().getDepartment()
    // or issue.getLocation() inside IssueResponse.from() throws
    // LazyInitializationException ("no Session") because Hibernate already
    // closed the session by the time the mapping runs.
    @Transactional(readOnly = true)
    public List<IssueResponse> getMyIssues() {
        User me = getCurrentUser();
        return issueRepository.findByReporterId(me.getId())
                .stream().map(IssueResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public List<IssueResponse> getAllIssues() {
        return issueRepository.findAll().stream().map(IssueResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public IssueResponse getIssueById(Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));

        User me = getCurrentUser();
        if (!"ADMIN".equals(me.getRole()) && !issue.getReporter().getId().equals(me.getId())) {
            throw new RuntimeException("Access denied");
        }
        return IssueResponse.from(issue);
    }

    // ---------- UPDATE STATUS (Admin action) ----------
    @Transactional
    public IssueResponse updateStatus(Long id, UpdateStatusRequest req) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));

        String oldStatus = issue.getStatus();
        String newStatus = req.getStatus();

        issue.setStatus(newStatus);
        if (req.getNote() != null) issue.setResolutionNote(req.getNote());

        if ("RESOLVED".equals(newStatus)) {
            issue.setResolvedAt(LocalDateTime.now());
        }

        issue = issueRepository.save(issue);

        if ("RESOLVED".equals(newStatus)) {
            emailService.sendIssueResolved(issue);
        } else {
            emailService.sendStatusChanged(issue, oldStatus, newStatus);
        }
        return IssueResponse.from(issue);
    }

    // ---------- REOPEN (user action) ----------
    @Transactional
    public IssueResponse reopen(Long id) {
        Issue issue = issueRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Issue not found: " + id));

        User me = getCurrentUser();
        if (!issue.getReporter().getId().equals(me.getId())) {
            throw new RuntimeException("Only the reporter can reopen");
        }
        if (!"RESOLVED".equals(issue.getStatus())) {
            throw new RuntimeException("Only RESOLVED issues can be reopened");
        }

        issue.setStatus("REOPENED");
        issue.setResolvedAt(null);
        issue = issueRepository.save(issue);

        emailService.sendStatusChanged(issue, "RESOLVED", "REOPENED");
        return IssueResponse.from(issue);
    }

    // ---------- helpers ----------
    private String generateTicketNumber() {
        long count = issueRepository.count() + 1;
        return String.format("OD-%d-%05d", Year.now().getValue(), count);
    }

    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }
}
