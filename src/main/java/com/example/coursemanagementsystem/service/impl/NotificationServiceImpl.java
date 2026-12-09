package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.entity.PaymentEntity;
import com.example.coursemanagementsystem.entity.UserEntity;
import com.example.coursemanagementsystem.enums.PaymentStatus;
import com.example.coursemanagementsystem.repository.PaymentRepository;
import com.example.coursemanagementsystem.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {
    private final PaymentRepository paymentRepository;

    @Override
    @Scheduled(cron = "0 0 9 * * *")
    @Transactional(readOnly = true)
    public void sendOverduePaymentReminders() {
        List<PaymentEntity> overduePayments = paymentRepository
                .findByStatusAndDueDateBefore(PaymentStatus.PENDING, LocalDate.now());

        if (overduePayments.isEmpty()) {
            log.info("No overdue payments found today.");
            return;
        }

        for (PaymentEntity payment : overduePayments) {
            UserEntity student = payment.getEnrollment().getStudent();
            log.warn("NOTIFICATION -> Dear {}, your payment of {} AZN for group '{}' was due on {}. Please complete your payment.",
                    student.getFullName(),
                    payment.getFinalAmount(),
                    payment.getEnrollment().getGroup().getName(),
                    payment.getDueDate());
        }
    }

}
