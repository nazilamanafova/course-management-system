package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.requestDto.AbsenceRequest;
import com.example.coursemanagementsystem.dto.responseDto.AbsenceResponse;
import com.example.coursemanagementsystem.dto.responseDto.AttendanceSummaryResponse;
import com.example.coursemanagementsystem.entity.*;
import com.example.coursemanagementsystem.enums.EnrollmentStatus;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.DuplicateResourceException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.mapper.AttendanceMapper;
import com.example.coursemanagementsystem.repository.*;
import com.example.coursemanagementsystem.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class AttendanceServiceImpl implements AttendanceService {


    private static final double MIN_ATTENDANCE_PERCENT = 75.0;

    private final AttendanceRecordRepository attendanceRecordRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final CourseGroupRepository courseGroupRepository;
    private final LessonSlotRepository lessonSlotRepository;
    private final UserRepository userRepository;
    private final AttendanceMapper attendanceMapper;

    @Override
    @Transactional
    public AbsenceResponse markAbsence(String teacherEmail, AbsenceRequest request) {
        EnrollmentEntity enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));
        CourseGroupEntity group = enrollment.getGroup();

        checkOwnGroup(group, teacherEmail);

        if (enrollment.getStatus() != EnrollmentStatus.ACTIVE) {
            throw new BusinessException("Enrollment is not active");
        }

        LocalDate date = request.getAbsenceDate();

        if ((group.getStartDate() != null && date.isBefore(group.getStartDate()))
                || (group.getEndDate() != null && date.isAfter(group.getEndDate()))) {
            throw new BusinessException("Date is outside the group's period");
        }

        List<LessonSlotEntity> slots = lessonSlotRepository.findByGroupId(group.getId());
        if (!slots.isEmpty()
                && slots.stream().noneMatch(s -> s.getDayOfWeek() == date.getDayOfWeek())) {
            throw new BusinessException("Group has no lesson on " + date.getDayOfWeek());
        }

        if (attendanceRecordRepository.existsByEnrollmentIdAndAbsenceDate(enrollment.getId(), date)) {
            throw new DuplicateResourceException("Absence already recorded for this date");
        }
        AttendanceRecordEntity record = new AttendanceRecordEntity();
        record.setEnrollment(enrollment);
        record.setAbsenceDate(date);
        record.setReason(request.getReason());

        AttendanceRecordEntity saved = attendanceRecordRepository.save(record);
        log.info("Absence recorded: enrollment {}, date {}", enrollment.getId(), date);
        return attendanceMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceSummaryResponse> getMyAttendance(String studentEmail) {
        UserEntity student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        return enrollmentRepository.findByStudentId(student.getId()).stream()
                .map(this::buildSummary)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AbsenceResponse> getGroupAbsences(String teacherEmail, Long groupId) {
        CourseGroupEntity group = courseGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));

        checkOwnGroup(group, teacherEmail);

        return attendanceRecordRepository.findByEnrollmentGroupId(groupId).stream()
                .map(attendanceMapper::toResponse)
                .toList();
    }
    private AttendanceSummaryResponse buildSummary(EnrollmentEntity enrollment) {
        CourseGroupEntity group = enrollment.getGroup();
        long absences = attendanceRecordRepository.countByEnrollmentId(enrollment.getId());
        Integer total = group.getTotalSessions();

        double percent = 100.0;
        if (total != null && total > 0) {
            long attended = Math.max(total - absences, 0);
            percent = Math.round(attended * 1000.0 / total) / 10.0;
        }

        AttendanceSummaryResponse response = new AttendanceSummaryResponse();
        response.setEnrollmentId(enrollment.getId());
        response.setGroupId(group.getId());
        response.setGroupName(group.getName());
        response.setTotalSessions(total);
        response.setAbsences(absences);
        response.setAttendancePercent(percent);
        response.setBelowThreshold(percent < MIN_ATTENDANCE_PERCENT);
        return response;
    }

    private void checkOwnGroup(CourseGroupEntity group, String teacherEmail) {
        if (group.getTeacher() == null || !group.getTeacher().getEmail().equals(teacherEmail)) {
            throw new AccessDeniedException("You can only manage attendance of your own groups");
        }
    }

}
