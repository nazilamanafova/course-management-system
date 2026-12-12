package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.responseDto.EnrollmentResponse
import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.entity.EnrollmentEntity
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.AccessStatus
import com.example.coursemanagementsystem.enums.GroupStatus
import com.example.coursemanagementsystem.exception.AccessFrozenException
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.mapper.StudentEnrollmentMapper
import com.example.coursemanagementsystem.repository.CourseGroupRepository
import com.example.coursemanagementsystem.repository.EnrollmentRepository
import com.example.coursemanagementsystem.repository.UserRepository
import spock.lang.Specification
import spock.lang.Subject

class StudentEnrollmentServiceImplSpec extends Specification {
    EnrollmentRepository enrollmentRepository = Mock()
    CourseGroupRepository courseGroupRepository = Mock()
    UserRepository userRepository = Mock()
    StudentEnrollmentMapper studentEnrollmentMapper = Mock()

    @Subject
    StudentEnrollmentServiceImpl studentEnrollmentService = new StudentEnrollmentServiceImpl(
            enrollmentRepository,
            courseGroupRepository,
            userRepository,
            studentEnrollmentMapper
    )

    def "should enroll student and increment enrolledCount when group is open"() {
        given:
        def email = "ali@test.com"
        def groupId = 1L
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.ACTIVE)
        def group = new CourseGroupEntity(id: groupId, status: GroupStatus.OPEN, enrolledCount: 2, capacity: 10)
        def enrollmentEntity = new EnrollmentEntity(student: student, group: group)
        def savedEnrollment = new EnrollmentEntity(id: 100L, student: student, group: group)
        def expectedResponse = new EnrollmentResponse()

        userRepository.findByEmail(email) >> Optional.of(student)
        courseGroupRepository.findById(groupId) >> Optional.of(group)
        enrollmentRepository.existsByStudentIdAndGroupId(10L, groupId) >> false
        studentEnrollmentMapper.toEntity(student, group) >> enrollmentEntity
        enrollmentRepository.save(enrollmentEntity) >> savedEnrollment
        studentEnrollmentMapper.toResponse(savedEnrollment) >> expectedResponse

        when:
        def result = studentEnrollmentService.enroll(email, groupId)

        then:
        result == expectedResponse
        group.enrolledCount == 3
        group.status == GroupStatus.OPEN
        1 * courseGroupRepository.save(group)
    }

    def "should set group status to FULL when last available spot is filled"() {
        given:
        def email = "ali@test.com"
        def groupId = 1L
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.ACTIVE)
        def group = new CourseGroupEntity(id: groupId, status: GroupStatus.OPEN, enrolledCount: 9, capacity: 10)
        def enrollmentEntity = new EnrollmentEntity(student: student, group: group)
        def savedEnrollment = new EnrollmentEntity(id: 100L, student: student, group: group)

        userRepository.findByEmail(email) >> Optional.of(student)
        courseGroupRepository.findById(groupId) >> Optional.of(group)
        enrollmentRepository.existsByStudentIdAndGroupId(10L, groupId) >> false
        studentEnrollmentMapper.toEntity(student, group) >> enrollmentEntity
        enrollmentRepository.save(enrollmentEntity) >> savedEnrollment
        studentEnrollmentMapper.toResponse(savedEnrollment) >> new EnrollmentResponse()

        when:
        studentEnrollmentService.enroll(email, groupId)

        then:
        group.enrolledCount == 10
        group.status == GroupStatus.FULL
        1 * courseGroupRepository.save(group)
    }

    def "should throw ResourceNotFoundException when student is not found"() {
        given:
        def email = "missing@test.com"
        userRepository.findByEmail(email) >> Optional.empty()

        when:
        studentEnrollmentService.enroll(email, 1L)

        then:
        def ex = thrown(ResourceNotFoundException)
        ex.message == "Student not found"
        0 * enrollmentRepository.save(_)
    }

    def "should throw AccessFrozenException when student account is frozen"() {
        given:
        def email = "frozen@test.com"
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.FROZEN)
        userRepository.findByEmail(email) >> Optional.of(student)

        when:
        studentEnrollmentService.enroll(email, 1L)

        then:
        def ex = thrown(AccessFrozenException)
        ex.message == "Your account is frozen"
        0 * enrollmentRepository.save(_)
    }

    def "should throw ResourceNotFoundException when group is not found"() {
        given:
        def email = "ali@test.com"
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.ACTIVE)
        userRepository.findByEmail(email) >> Optional.of(student)
        courseGroupRepository.findById(99L) >> Optional.empty()

        when:
        studentEnrollmentService.enroll(email, 99L)

        then:
        def ex = thrown(ResourceNotFoundException)
        ex.message == "Group not found"
        0 * enrollmentRepository.save(_)
    }

    def "should throw BusinessException when group is not open"() {
        given:
        def email = "ali@test.com"
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.ACTIVE)
        def group = new CourseGroupEntity(id: 1L, status: GroupStatus.FULL, enrolledCount: 10, capacity: 10)

        userRepository.findByEmail(email) >> Optional.of(student)
        courseGroupRepository.findById(1L) >> Optional.of(group)

        when:
        studentEnrollmentService.enroll(email, 1L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Group is not open for enrollment"
        0 * enrollmentRepository.save(_)
    }

    def "should throw BusinessException when student is already enrolled in group"() {
        given:
        def email = "ali@test.com"
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.ACTIVE)
        def group = new CourseGroupEntity(id: 1L, status: GroupStatus.OPEN, enrolledCount: 2, capacity: 10)

        userRepository.findByEmail(email) >> Optional.of(student)
        courseGroupRepository.findById(1L) >> Optional.of(group)
        enrollmentRepository.existsByStudentIdAndGroupId(10L, 1L) >> true

        when:
        studentEnrollmentService.enroll(email, 1L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Already enrolled in this group"
        0 * enrollmentRepository.save(_)
    }

    def "should throw BusinessException when group capacity is reached"() {
        given:
        def email = "ali@test.com"
        def student = new UserEntity(id: 10L, email: email, accessStatus: AccessStatus.ACTIVE)
        def group = new CourseGroupEntity(id: 1L, status: GroupStatus.OPEN, enrolledCount: 10, capacity: 10)

        userRepository.findByEmail(email) >> Optional.of(student)
        courseGroupRepository.findById(1L) >> Optional.of(group)
        enrollmentRepository.existsByStudentIdAndGroupId(10L, 1L) >> false

        when:
        studentEnrollmentService.enroll(email, 1L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Group is full"
        0 * enrollmentRepository.save(_)
    }

    def "should return student enrollments list when student exists"() {
        given:
        def email = "ali@test.com"
        def student = new UserEntity(id: 10L, email: email)
        def enrollment = new EnrollmentEntity(id: 1L)
        def expectedResponse = new EnrollmentResponse()

        userRepository.findByEmail(email) >> Optional.of(student)
        enrollmentRepository.findByStudentId(10L) >> [enrollment]
        studentEnrollmentMapper.toResponseList([enrollment]) >> [expectedResponse]

        when:
        def result = studentEnrollmentService.getMyEnrollments(email)

        then:
        result.size() == 1
        result[0] == expectedResponse
    }

    def "should throw ResourceNotFoundException in getMyEnrollments when student is not found"() {
        given:
        def email = "missing@test.com"
        userRepository.findByEmail(email) >> Optional.empty()

        when:
        studentEnrollmentService.getMyEnrollments(email)

        then:
        def ex = thrown(ResourceNotFoundException)
        ex.message == "Student not found"
    }
}
