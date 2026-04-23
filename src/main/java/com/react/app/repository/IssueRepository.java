package com.react.app.repository;

import com.react.app.entity.Issue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface IssueRepository extends JpaRepository<Issue, Long> {

    // Derived query: WHERE reporter_id = ?
    List<Issue> findByReporterId(Long reporterId);

    // Used by dashboard
    long countByStatus(String status);

    long countByReporterIdAndStatus(Long reporterId, String status);
}
