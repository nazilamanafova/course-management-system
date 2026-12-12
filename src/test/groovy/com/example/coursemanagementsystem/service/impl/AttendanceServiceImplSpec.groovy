package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.requestDto.AbsenceRequest
import com.example.coursemanagementsystem.dto.responseDto.AbsenceResponse
import com.example.coursemanagementsystem.dto.responseDto.AttendanceSummaryResponse
import com.example.coursemanagementsystem.entity.AttendanceRecordEntity
import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.entity.EnrollmentEntity
import com.example.coursemanagementsystem.entity.LessonSlotEntity
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.EnrollmentStatus
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.DuplicateResourceException
import com.example.coursemanagementsystem.mapper.AttendanceMapper
import com.example.coursemanagementsystem.repository.AttendanceRecordRepository
import com.example.coursemanagementsystem.repository.CourseGroupRepository
import com.example.coursemanagementsystem.repository.EnrollmentRepository
import com.example.coursemanagementsystem.repository.LessonSlotRepository
import com.example.coursemanagementsystem.repository.UserRepository
import spock.lang.Specification
import spock.lang.Subject

import java.time.DayOfWeek
import java.time.LocalDate

class AttendanceServiceImplSpec extends Specification {
    AttendanceRecordRepository attendanceRecordRepository = Mock()
    EnrollmentRepository enrollmentRepository = Mock()
    CourseGroupRepository courseGroupRepository = Mock()
    LessonSlotRepository lessonSlotRepository = Mock()
    UserRepository userRepository = Mock()
    AttendanceMapper attendanceMapper = Mock()

    @Subject
    AttendanceServiceImpl attendanceService = new AttendanceServiceImpl(
            attendanceRecordRepository,
            enrollmentRepository,
            courseGroupRepository,
            lessonSlotRepository,
            userRepository,
            attendanceMapper
    )

    def "should mark absence successfully when date matches lesson slot"() {
        given:
        def teacher = new UserEntity(email: "teacher@test.com")
        def monday = LocalDate.of(2027, 1, 11)
        def group = new CourseGroupEntity(id: 1L, teacher: teacher, startDate: LocalDate.of(2027, 1, 1), endDate: LocalDate.of(2027, 6, 1))
        def enrollment = new EnrollmentEntity(id: 4L, group: group, status: EnrollmentStatus.ACTIVE)
        def slot = new LessonSlotEntity(dayOfWeek: DayOfWeek.MONDAY)
        def request = new AbsenceRequest(enrollmentId: 4L, absenceDate: monday, reason: "Sick")
        def recordEntity = new AttendanceRecordEntity(enrollment: enrollment, absenceDate: monday, reason: "Sick")
        def savedRecord = new AttendanceRecordEntity(id: 1L)
        def expectedResponse = new AbsenceResponse(id: 1L)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        lessonSlotRepository.findByGroupId(1L) >> [slot]
        attendanceRecordRepository.existsByEnrollmentIdAndAbsenceDate(4L, monday) >> false
        attendanceMapper.toEntity(request, enrollment) >> recordEntity
        attendanceMapper.toResponse(savedRecord) >> expectedResponse

        when:
        def result = attendanceService.markAbsence("teacher@test.com", request)

        then:
        1 * attendanceRecordRepository.save(recordEntity) >> savedRecord
        result == expectedResponse
    }

    def "should throw AccessDeniedException when teacher does not own the group"() {
        given:
        def otherTeacher = new UserEntity(email: "other@test.com")
        def group = new CourseGroupEntity(id: 1L, teacher: otherTeacher)
        def enrollment = new EnrollmentEntity(id: 4L, group: group)
        def request = new AbsenceRequest(enrollmentId: 4L, absenceDate: LocalDate.now())

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)

        when:
        attendanceService.markAbsence("teacher@test.com", request)

        then:
        thrown(org.springframework.security.access.AccessDeniedException)
    }

    def "should throw BusinessException when group has no lesson on absence date"() {
        given:
        def teacher = new UserEntity(email: "teacher@test.com")
        def tuesday = LocalDate.of(2027, 1, 12)
        def group = new CourseGroupEntity(id: 1L, teacher: teacher, startDate: LocalDate.of(2027, 1, 1), endDate: LocalDate.of(2027, 6, 1))
        def enrollment = new EnrollmentEntity(id: 4L, group: group, status: EnrollmentStatus.ACTIVE)
        def slot = new LessonSlotEntity(dayOfWeek: DayOfWeek.MONDAY)
        def request = new AbsenceRequest(enrollmentId: 4L, absenceDate: tuesday)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        lessonSlotRepository.findByGroupId(1L) >> [slot]

        when:
        attendanceService.markAbsence("teacher@test.com", request)

        then:
        def ex = thrown(BusinessException)
        ex.message.contains("Group has no lesson on")
    }
    def "should throw DuplicateResourceException when absence is already recorded for date"() {
        given:
        def teacher = new UserEntity(email: "teacher@test.com")
        def date = LocalDate.of(2027, 1, 11)
        def group = new CourseGroupEntity(id: 1L, teacher: teacher)
        def enrollment = new EnrollmentEntity(id: 4L, group: group, status: EnrollmentStatus.ACTIVE)
        def request = new AbsenceRequest(enrollmentId: 4L, absenceDate: date)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        lessonSlotRepository.findByGroupId(1L) >> []
        attendanceRecordRepository.existsByEnrollmentIdAndAbsenceDate(4L, date) >> true

        when:
        attendanceService.markAbsence("teacher@test.com", request)

        then:
        thrown(DuplicateResourceException)
    }

    def "should calculate student attendance summary and flag below threshold"() {
        given:
        def student = new UserEntity(id: 6L, email: "ali@test.com")
        def group = new CourseGroupEntity(id: 1L, name: "Java-2027", totalSessions: 20)
        def enrollment = new EnrollmentEntity(id: 4L, group: group)
        def expectedSummary = new AttendanceSummaryResponse(
                enrollmentId: 4L, groupId: 1L, groupName: "Java-2027",
                totalSessions: 20, absences: 6L, attendancePercent: 70.0d, belowThreshold: true
        )

        userRepository.findByEmail("ali@test.com") >> Optional.of(student)
        enrollmentRepository.findByStudentId(6L) >> [enrollment]
        attendanceRecordRepository.countByEnrollmentId(4L) >> 6L
        attendanceMapper.toSummaryResponse(enrollment, 6L, 70.0d, true) >> expectedSummary

        when:
        def summaries = attendanceService.getMyAttendance("ali@test.com")

        then:
        summaries.size() == 1
        summaries[0].attendancePercent == 70.0d
        summaries[0].belowThreshold == true
    }
}
