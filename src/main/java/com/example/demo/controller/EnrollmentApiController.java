package com.example.demo.controller;

import java.security.Principal;
import java.util.List;
import java.util.Map;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.example.demo.model.service.EnrollmentService;

@RestController
@RequestMapping("/api/enrollments")
public class EnrollmentApiController {
    private final EnrollmentService enrollmentService;

    public EnrollmentApiController(EnrollmentService enrollmentService) {
        this.enrollmentService = enrollmentService;
    }

    @PostMapping
    public Map<String, Object> enroll(@RequestParam List<Long> postIds, Principal principal) {
        int count = enrollmentService.confirm(principal.getName(), postIds);
        return Map.of("username", principal.getName(), "message", count + "개 모집글 신청이 확정되었습니다.");
    }
}
