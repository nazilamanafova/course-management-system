package com.example.coursemanagementsystem.service.impl

import com.example.coursemanagementsystem.entity.CourseGroupEntity
import com.example.coursemanagementsystem.entity.EnrollmentEntity
import com.example.coursemanagementsystem.entity.PaymentEntity
import com.example.coursemanagementsystem.entity.UserEntity
import com.example.coursemanagementsystem.enums.PaymentStatus
import com.example.coursemanagementsystem.repository.PaymentRepository
import spock.lang.Specification
import spock.lang.Subject

import java.time.LocalDate

class NotificationServiceImplSpec extends Specification{
    PaymentRepository paymentRepository = Mock()

    @Subject
    NotificationServiceImpl notificationService = new NotificationServiceImpl(paymentRepository)

    def "should send reminders when overdue pending payments exist"() {
        given:
        def student = new UserEntity(fullName: "Ali Veliyev", email: "ali@test.com")
        def group = new CourseGroupEntity(name: "Java-2027")
        def enrollment = new EnrollmentEntity(student: student, group: group)
        def overduePayment = new PaymentEntity(
                enrollment: enrollment,
                finalAmount: new BigDecimal("100.00"),
                dueDate: LocalDate.now().minusDays(2),
                status: PaymentStatus.PENDING
        )

        when:
        notificationService.sendOverduePaymentReminders()

        then:
        1 * paymentRepository.findByStatusAndDueDateBefore(PaymentStatus.PENDING, LocalDate.now()) >> [overduePayment]
        noExceptionThrown()
    }
    def "should do nothing when there are no overdue payments"() {
        when:
        notificationService.sendOverduePaymentReminders()

        then:
        1 * paymentRepository.findByStatusAndDueDateBefore(PaymentStatus.PENDING, LocalDate.now()) >> []
        noExceptionThrown()
    }
}
