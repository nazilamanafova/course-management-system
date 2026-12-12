package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.dto.requestDto.PaymentRequest
import com.example.coursemanagementsystem.dto.responseDto.PaymentResponse
import com.example.coursemanagementsystem.entity.CourseEntity
import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.entity.EnrollmentEntity
import com.example.coursemanagementsystem.entity.PaymentEntity
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.PaymentStatus
import com.example.coursemanagementsystem.enums.Role
import com.example.coursemanagementsystem.exception.BusinessException
import com.example.coursemanagementsystem.exception.DuplicateResourceException
import com.example.coursemanagementsystem.exception.ResourceNotFoundException
import com.example.coursemanagementsystem.mapper.PaymentMapper
import com.example.coursemanagementsystem.repository.EnrollmentRepository
import com.example.coursemanagementsystem.repository.PaymentRepository
import com.example.coursemanagementsystem.repository.UserRepository
import spock.lang.Specification
import spock.lang.Subject

import java.time.LocalDate

class PaymentServiceImplSpec extends Specification {

    PaymentRepository paymentRepository = Mock()
    EnrollmentRepository enrollmentRepository = Mock()
    UserRepository userRepository = Mock()
    PaymentMapper paymentMapper = Mock()

    @Subject
    PaymentServiceImpl paymentService = new PaymentServiceImpl(
            paymentRepository,
            enrollmentRepository,
            userRepository,
            paymentMapper
    )

    def "should create payment successfully with discount applied"() {
        given:
        def course = new CourseEntity(price: new BigDecimal("200.00"))
        def group = new CourseGroupEntity(course: course)
        def enrollment = new EnrollmentEntity(id: 1L, group: group)
        def request = new PaymentRequest(enrollmentId: 1L, discount: new BigDecimal("50.00"), dueDate: LocalDate.now().plusDays(10))
        def paymentEntity = new PaymentEntity(originalAmount: new BigDecimal("200.00"), discount: new BigDecimal("50.00"), finalAmount: new BigDecimal("150.00"))
        def savedPayment = new PaymentEntity(id: 10L, originalAmount: new BigDecimal("200.00"), discount: new BigDecimal("50.00"), finalAmount: new BigDecimal("150.00"))
        def expectedResponse = new PaymentResponse(id: 10L)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)
        paymentRepository.existsByEnrollmentId(1L) >> false
        paymentMapper.toEntity(request, enrollment, new BigDecimal("200.00"), new BigDecimal("50.00"), new BigDecimal("150.00")) >> paymentEntity
        paymentMapper.toResponse(savedPayment) >> expectedResponse

        when:
        def result = paymentService.create(request)

        then:
        1 * paymentRepository.save(paymentEntity) >> savedPayment
        result == expectedResponse
    }

    def "should throw ResourceNotFoundException when enrollment is not found during payment creation"() {
        given:
        def request = new PaymentRequest(enrollmentId: 99L)
        enrollmentRepository.findById(99L) >> Optional.empty()

        when:
        paymentService.create(request)

        then:
        def ex = thrown(ResourceNotFoundException)
        ex.message == "Enrollment not found"
        0 * paymentRepository.save(_)
    }

    def "should throw DuplicateResourceException when payment already exists for enrollment"() {
        given:
        def enrollment = new EnrollmentEntity(id: 1L)
        def request = new PaymentRequest(enrollmentId: 1L)

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)
        paymentRepository.existsByEnrollmentId(1L) >> true

        when:
        paymentService.create(request)

        then:
        def ex = thrown(DuplicateResourceException)
        ex.message == "Payment already exists for this enrollment"
        0 * paymentRepository.save(_)
    }

    def "should throw BusinessException when discount exceeds course price"() {
        given:
        def course = new CourseEntity(price: new BigDecimal("100.00"))
        def group = new CourseGroupEntity(course: course)
        def enrollment = new EnrollmentEntity(id: 1L, group: group)
        def request = new PaymentRequest(enrollmentId: 1L, discount: new BigDecimal("150.00"))

        enrollmentRepository.findById(1L) >> Optional.of(enrollment)
        paymentRepository.existsByEnrollmentId(1L) >> false

        when:
        paymentService.create(request)

        then:
        def ex = thrown(BusinessException)
        ex.message == "Discount cannot exceed course price"
        0 * paymentRepository.save(_)
    }

    def "should complete payment and deduct balance when student has sufficient funds"() {
        given:
        def student = new UserEntity(id: 5L, email: "ali@test.com", balance: new BigDecimal("200.00"))
        def enrollment = new EnrollmentEntity(student: student)
        def payment = new PaymentEntity(id: 1L, enrollment: enrollment, finalAmount: new BigDecimal("120.00"),
                status: PaymentStatus.PENDING)
        def expectedResponse = new PaymentResponse(id: 1L, status: PaymentStatus.PAID)

        paymentRepository.findById(1L) >> Optional.of(payment)
        paymentMapper.toResponse(payment) >> expectedResponse

        when:
        def result = paymentService.pay(1L, "ali@test.com")

        then:
        1 * userRepository.save(student)
        1 * paymentRepository.save(payment) >> payment
        result == expectedResponse
        student.balance == new BigDecimal("80.00")
        payment.status == PaymentStatus.PAID
        payment.paidDate == LocalDate.now()
    }

    def "should throw AccessDeniedException when student tries to pay another student's payment"() {
        given:
        def owner = new UserEntity(email: "owner@test.com")
        def enrollment = new EnrollmentEntity(student: owner)
        def payment = new PaymentEntity(id: 1L, enrollment: enrollment)

        paymentRepository.findById(1L) >> Optional.of(payment)

        when:
        paymentService.pay(1L, "hacker@test.com")

        then:
        def ex = thrown(org.springframework.security.access.AccessDeniedException)
        ex.message == "You can only pay your own payments"
        0 * userRepository.save(_)
    }

    def "should throw BusinessException when payment is already paid"() {
        given:
        def student = new UserEntity(email: "ali@test.com")
        def enrollment = new EnrollmentEntity(student: student)
        def payment = new PaymentEntity(id: 1L, enrollment: enrollment, status: PaymentStatus.PAID)

        paymentRepository.findById(1L) >> Optional.of(payment)

        when:
        paymentService.pay(1L, "ali@test.com")

        then:
        def ex = thrown(BusinessException)
        ex.message == "Payment is already paid"
        0 * userRepository.save(_)
    }

    def "should throw BusinessException when student balance is insufficient"() {
        given:
        def student = new UserEntity(email: "ali@test.com", balance: new BigDecimal("50.00"))
        def enrollment = new EnrollmentEntity(student: student)
        def payment = new PaymentEntity(id: 1L, enrollment: enrollment, finalAmount: new BigDecimal("100.00"),
                status: PaymentStatus.PENDING)

        paymentRepository.findById(1L) >> Optional.of(payment)

        when:
        paymentService.pay(1L, "ali@test.com")

        then:
        def ex = thrown(BusinessException)
        ex.message == "Insufficient balance"
        0 * userRepository.save(_)
    }

    def "should return list of student payments when student exists"() {
        given:
        def student = new UserEntity(id: 5L, email: "ali@test.com")
        def payment = new PaymentEntity(id: 1L)
        def response = new PaymentResponse(id: 1L)

        userRepository.findByEmail("ali@test.com") >> Optional.of(student)
        paymentRepository.findByEnrollmentStudentId(5L) >> [payment]
        paymentMapper.toResponseList(_) >> List.of(response)

        when:
        def result = paymentService.getMyPayments("ali@test.com")

        then:
        result.size() == 1
        result[0] == response
    }

    def "should top up balance successfully for a student"() {
        given:
        def student = new UserEntity(id: 5L, role: Role.STUDENT, balance: new BigDecimal("100.00"))
        userRepository.findById(5L) >> Optional.of(student)

        when:
        def newBalance = paymentService.topUpBalance(5L, new BigDecimal("250.00"))

        then:
        newBalance == new BigDecimal("350.00")
        student.balance == new BigDecimal("350.00")
        1 * userRepository.save(student)
    }

    def "should throw BusinessException when topping up balance for a non-student user"() {
        given:
        def teacher = new UserEntity(id: 8L, role: Role.TEACHER, balance: BigDecimal.ZERO)
        userRepository.findById(8L) >> Optional.of(teacher)

        when:
        paymentService.topUpBalance(8L, new BigDecimal("100.00"))

        then:
        def ex = thrown(BusinessException)
        ex.message == "Balance can only be topped up for students"
        0 * userRepository.save(_)
    }
}
