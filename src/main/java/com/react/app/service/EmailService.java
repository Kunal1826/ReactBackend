package com.react.app.service;

import com.react.app.entity.Issue;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.nio.charset.StandardCharsets;

/**
 * Sends HTML emails using Thymeleaf templates.
 * If app.mail.enabled=false it just logs - useful while developing without SMTP.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.enabled}")
    private boolean enabled;

    @Value("${app.mail.from}")
    private String from;

    public void sendIssueCreated(Issue issue) {
        Context ctx = new Context();
        ctx.setVariable("issue", issue);
        send(issue.getReporter().getEmail(),
             "[" + issue.getTicketNumber() + "] Issue received",
             "emails/issue-created", ctx);
    }

    public void sendStatusChanged(Issue issue, String oldStatus, String newStatus) {
        Context ctx = new Context();
        ctx.setVariable("issue", issue);
        ctx.setVariable("oldStatus", oldStatus);
        ctx.setVariable("newStatus", newStatus);
        send(issue.getReporter().getEmail(),
             "[" + issue.getTicketNumber() + "] Status: " + newStatus,
             "emails/status-changed", ctx);
    }

    public void sendIssueResolved(Issue issue) {
        Context ctx = new Context();
        ctx.setVariable("issue", issue);
        send(issue.getReporter().getEmail(),
             "[" + issue.getTicketNumber() + "] Resolved",
             "emails/issue-resolved", ctx);
    }

    private void send(String to, String subject, String template, Context ctx) {
        if (!enabled) {
            log.info("[mail disabled] would send to {} subject={}", to, subject);
            return;
        }
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, StandardCharsets.UTF_8.name());
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(templateEngine.process(template, ctx), true);
            mailSender.send(message);
            log.info("Email sent to {}", to);
        } catch (Exception e) {
            // Don't fail the API call because email couldn't send
            log.error("Failed to send email to {}: {}", to, e.getMessage());
        }
    }
}
