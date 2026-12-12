package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.requestDto.ExamResultRequest
import com.example.coursemanagementsystem.dto.responseDto.ExamResultResponse
import com.example.coursemanagementsystem.entity.EnrollmentEntity
import com.example.coursemanagementsystem.entity.ExamResultEntity
import com.example.coursemanagementsystem.enums.EnrollmentStatus
import com.example.coursemanagementsystem.enums.GradeLetter
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.DuplicateResourceException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.mapper.ExamResultMapper
import com.example.coursemanagementsystem.repository.EnrollmentRepository
import com.example.coursemanagementsystem.repository.ExamResultRepository
import spock.lang.Specification
import spock.lang.Subject

class ExamResultServiceImplSpec extends Specification {
    EnrollmentRepository enrollmentRepository = Mock()
    ExamResultRepository examResultRepository = Mock()
    ExamResultMapper examResultMapper = Mock()

    @Subject
    ExamResultServiceImpl examResultService = new ExamResultServiceImpl(
            enrollmentRepository,
            examResultRepository,
            examResultMapper
    )

    def "should save exam result and calculate final score and grade"() {
        given:
        def enrollment = new EnrollmentEntity(id: 1L, status: EnrollmentStatus.ACTIVE, classScore: 35.0d)
        def request = new ExamResultRequest(enrollmentId: 1L, examScore: 50.0d)
        def resultEntity = new ExamResultEntity(enrollment: enrollment, examScore: 50.0d, finalScore: 85.0d, grade: GradeLetter.B)
        def savedEntity = new ExamResultEntity(finalScore: 85.0d, grade: GradeLetter.B)
        def expectedResponse = new ExamResultResponse(finalScore: 85.0d, grade: GradeLetter.B)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)
        examResultRepository.existsByEnrollmentId(1L) >> false
        examResultMapper.toEntity(enrollment, 50.0d, 85.0d, GradeLetter.B) >> resultEntity
        examResultMapper.toResponse(savedEntity) >> expectedResponse

        when:
        def result = examResultService.saveResult(request)

        then:
        1 * examResultRepository.save(resultEntity) >> savedEntity
        result == expectedResponse
    }

    def "should assign grade F when exam score is below minimum threshold"() {
        given:
        def enrollment = new EnrollmentEntity(id: 1L, status: EnrollmentStatus.ACTIVE, classScore: 45.0d)
        def request = new ExamResultRequest(enrollmentId: 1L, examScore: 20.0d)
        def resultEntity = new ExamResultEntity(enrollment: enrollment, examScore: 20.0d, finalScore: 65.0d, grade: GradeLetter.F)
        def savedEntity = new ExamResultEntity(finalScore: 65.0d, grade: GradeLetter.F)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)
        examResultRepository.existsByEnrollmentId(1L) >> false
        examResultMapper.toEntity(enrollment, 20.0d, 65.0d, GradeLetter.F) >> resultEntity
        examResultMapper.toResponse(savedEntity) >> new ExamResultResponse(grade: GradeLetter.F)

        when:
        examResultService.saveResult(request)

        then:
        1 * examResultRepository.save(resultEntity) >> savedEntity
    }

    def "should throw BusinessException when student failed due to absence"() {
        given:
        def enrollment = new EnrollmentEntity(id: 1L, status: EnrollmentStatus.FAILED_ABSENCE, classScore: 30.0d)
        def request = new ExamResultRequest(enrollmentId: 1L, examScore: 40.0d)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)

        when:
        examResultService.saveResult(request)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Student failed due to absence, exam score cannot be recorded"
    }

    def "should throw BusinessException when classScore is insufficient"() {
        given:
        def enrollment = new EnrollmentEntity(id: 1L, status: EnrollmentStatus.ACTIVE, classScore: 10.0d)
        def request = new ExamResultRequest(enrollmentId: 1L, examScore: 40.0d)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)

        when:
        examResultService.saveResult(request)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Student's course score is insufficient to take the final exam"
    }

    def "should throw DuplicateResourceException when exam result already exists"() {
        given:
        def enrollment = new EnrollmentEntity(id: 1L, status: EnrollmentStatus.ACTIVE, classScore: 30.0d)
        def request = new ExamResultRequest(enrollmentId: 1L, examScore: 40.0d)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)
        examResultRepository.existsByEnrollmentId(1L) >> true

        when:
        examResultService.saveResult(request)

        then:
        thrown(DuplicateResourceException)
    }

    def "should return exam result by enrollmentId"() {
        given:
        def entity = new ExamResultEntity(finalScore: 90.0d)
        def response = new ExamResultResponse(finalScore: 90.0d)

        examResultRepository.findByEnrollmentId(1L) >> Optional.of(entity)
        examResultMapper.toResponse(entity) >> response

        when:
        def result = examResultService.getResult(1L)

        then:
        result == response
    }

    def "should throw ResourceNotFoundException when exam result is not found"() {
        given:
        examResultRepository.findByEnrollmentId(99L) >> Optional.empty()

        when:
        examResultService.getResult(99L)

        then:
        thrown(ResourceNotFoundException)
    }
}
