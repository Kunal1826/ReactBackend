package com.react.app.controller;

import com.react.app.dto.CreateIssueRequest;
import com.react.app.dto.IssueResponse;
import com.react.app.dto.UpdateStatusRequest;
import com.react.app.service.IssueService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/issues")
@RequiredArgsConstructor
public class IssueController {

    private final IssueService issueService;

    // Any logged-in user can raise an issue
    @PostMapping
    public ResponseEntity<IssueResponse> createIssue(@Valid @RequestBody CreateIssueRequest request) {
        IssueResponse response = issueService.createIssue(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Get the current user's issues
    @GetMapping("/my")
    public ResponseEntity<List<IssueResponse>> getMyIssues() {
        return ResponseEntity.ok(issueService.getMyIssues());
    }

    // Get a single issue (service checks ownership)
    @GetMapping("/{id}")
    public ResponseEntity<IssueResponse> getIssue(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.getIssueById(id));
    }

    // Admin only - list all issues
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<IssueResponse>> getAllIssues() {
        return ResponseEntity.ok(issueService.getAllIssues());
    }

    // Admin only - update status / assign / add resolution note
    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<IssueResponse> updateStatus(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateStatusRequest request) {
        return ResponseEntity.ok(issueService.updateStatus(id, request));
    }

    // Reporter can reopen a resolved issue
    @PostMapping("/{id}/reopen")
    public ResponseEntity<IssueResponse> reopen(@PathVariable Long id) {
        return ResponseEntity.ok(issueService.reopen(id));
    }
}
