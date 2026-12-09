package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.entity.CertificateEntity
import com.example.coursemanagementsystem.entity.CourseEntity
import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.entity.EnrollmentEntity
import com.example.coursemanagementsystem.entity.ExamResultEntity
import com.example.coursemanagementsystem.entity.PaymentEntity
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.GradeLetter
import com.example.coursemanagementsystem.enums.PaymentStatus
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.DuplicateResourceException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.repository.AttendanceRecordRepository
import com.example.coursemanagementsystem.repository.CertificateRepository
import com.example.coursemanagementsystem.repository.EnrollmentRepository
import com.example.coursemanagementsystem.repository.ExamResultRepository
import com.example.coursemanagementsystem.repository.PaymentRepository
import com.example.coursemanagementsystem.repository.UserRepository
import spock.lang.Specification
import spock.lang.Subject

class CertificateServiceImplSpec extends Specification{
    CertificateRepository certificateRepository = Mock()
    EnrollmentRepository enrollmentRepository = Mock()
    ExamResultRepository examResultRepository = Mock()
    PaymentRepository paymentRepository = Mock()
    AttendanceRecordRepository attendanceRecordRepository = Mock()
    UserRepository userRepository = Mock()

    @Subject

    CertificateServiceImpl certificateService = new CertificateServiceImpl(
            certificateRepository,
            enrollmentRepository,
            examResultRepository,
            paymentRepository,
            attendanceRecordRepository,
            userRepository
    )

    def "should issue certificate successfully when all requirements are met"() {
        given:
        def student = new UserEntity(id: 1L, fullName: "Ali Veliyev")
        def course = new CourseEntity(name: "Java Backend")
        def group = new CourseGroupEntity(id: 2L, name: "Java-2027", course: course, totalSessions: 20)
        def enrollment = new EnrollmentEntity(id: 4L, student: student, group: group)
        def exam = new ExamResultEntity(finalScore: 85.0d, grade: GradeLetter.B)
        def payment = new PaymentEntity(status: PaymentStatus.PAID)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        certificateRepository.existsByEnrollmentId(4L) >> false
        examResultRepository.findByEnrollmentId(4L) >> Optional.of(exam)
        paymentRepository.findByEnrollmentId(4L) >> Optional.of(payment)
        attendanceRecordRepository.countByEnrollmentId(4L) >> 2L

        when:
        def result = certificateService.issue(4L)

        then:
        1 * certificateRepository.save(_ as CertificateEntity) >> { CertificateEntity c ->
            c.id = 10L
            return c
        }
        result.enrollmentId == 4L
        result.studentName == "Ali Veliyev"
        result.serialNumber.startsWith("CERT-4-")
        result.finalScore == 85.0d
        result.grade == GradeLetter.B
    }
    def "should throw DuplicateResourceException when certificate is already issued"() {
        given:
        def enrollment = new EnrollmentEntity(id: 4L)
        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        certificateRepository.existsByEnrollmentId(4L) >> true

        when:
        certificateService.issue(4L)

        then:
        def ex = thrown(DuplicateResourceException)
        ex.message == "Certificate already issued for this enrollment"
    }

    def "should throw BusinessException when student failed the exam"() {
        given:
        def enrollment = new EnrollmentEntity(id: 4L)
        def exam = new ExamResultEntity(finalScore: 40.0d, grade: GradeLetter.F)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        certificateRepository.existsByEnrollmentId(4L) >> false
        examResultRepository.findByEnrollmentId(4L) >> Optional.of(exam)

        when:
        certificateService.issue(4L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Student did not pass the exam"
    }

    def "should throw BusinessException when payment is not completed"() {
        given:
        def enrollment = new EnrollmentEntity(id: 4L)
        def exam = new ExamResultEntity(finalScore: 80.0d, grade: GradeLetter.C)
        def payment = new PaymentEntity(status: PaymentStatus.PENDING)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        certificateRepository.existsByEnrollmentId(4L) >> false
        examResultRepository.findByEnrollmentId(4L) >> Optional.of(exam)
        paymentRepository.findByEnrollmentId(4L) >> Optional.of(payment)

        when:
        certificateService.issue(4L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Payment is not completed"
    }

    def "should throw BusinessException when attendance is below 75 percent"() {
        given:
        def group = new CourseGroupEntity(totalSessions: 20)
        def enrollment = new EnrollmentEntity(id: 4L, group: group)
        def exam = new ExamResultEntity(finalScore: 80.0d, grade: GradeLetter.C)
        def payment = new PaymentEntity(status: PaymentStatus.PAID)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        certificateRepository.existsByEnrollmentId(4L) >> false
        examResultRepository.findByEnrollmentId(4L) >> Optional.of(exam)
        paymentRepository.findByEnrollmentId(4L) >> Optional.of(payment)
        attendanceRecordRepository.countByEnrollmentId(4L) >> 6L

        when:
        certificateService.issue(4L)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Attendance is below 75%"
    }

    def "should verify certificate successfully when hash matches"() {
        given:
        def student = new UserEntity(id: 1L, fullName: "Ali Veliyev")
        def course = new CourseEntity(name: "Java")
        def group = new CourseGroupEntity(name: "G1", course: course)
        def enrollment = new EnrollmentEntity(id: 4L, student: student, group: group)
        def exam = new ExamResultEntity(finalScore: 90.0d, grade: GradeLetter.A)

        enrollmentRepository.findById(4L) >> Optional.of(enrollment)
        certificateRepository.existsByEnrollmentId(4L) >> false
        examResultRepository.findByEnrollmentId(4L) >> Optional.of(exam)
        paymentRepository.findByEnrollmentId(4L) >> Optional.of(new PaymentEntity(status: PaymentStatus.PAID))
        attendanceRecordRepository.countByEnrollmentId(4L) >> 0L

        CertificateEntity savedCert = null
        certificateRepository.save(_ as CertificateEntity) >> { CertificateEntity c ->
            savedCert = c
            return c
        }
        certificateService.issue(4L)

        certificateRepository.findBySerialNumber(savedCert.serialNumber) >> Optional.of(savedCert)

        when:
        def verified = certificateService.verify(savedCert.serialNumber)

        then:
        verified.serialNumber == savedCert.serialNumber
        verified.finalScore == 90.0d
    }

    def "should throw ResourceNotFoundException when certificate serial number does not exist"() {
        given:
        certificateRepository.findBySerialNumber("CERT-0000") >> Optional.empty()

        when:
        certificateService.verify("CERT-0000")

        then:
        thrown(ResourceNotFoundException)
    }

}
