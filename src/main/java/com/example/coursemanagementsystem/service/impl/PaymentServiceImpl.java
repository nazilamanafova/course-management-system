package com.example.coursemanagementsystem.service.impl;

import com.example.coursemanagementsystem.dto.requestDto.PaymentRequest;
import com.example.coursemanagementsystem.dto.responseDto.PaymentResponse;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import com.example.coursemanagementsystem.entity.PaymentEntity;
import com.example.coursemanagementsystem.entity.UserEntity;
import com.example.coursemanagementsystem.enums.PaymentStatus;
import com.example.coursemanagementsystem.enums.Role;
import com.example.coursemanagementsystem.exception.BusinessException;
import com.example.coursemanagementsystem.exception.DuplicateResourceException;
import com.example.coursemanagementsystem.exception.ResourceNotFoundException;
import com.example.coursemanagementsystem.mapper.PaymentMapper;
import com.example.coursemanagementsystem.repository.EnrollmentRepository;
import com.example.coursemanagementsystem.repository.PaymentRepository;
import com.example.coursemanagementsystem.repository.UserRepository;
import com.example.coursemanagementsystem.service.PaymentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {
    private final PaymentRepository paymentRepository;
    private final EnrollmentRepository enrollmentRepository;
    private final UserRepository userRepository;
    private final PaymentMapper paymentMapper;


    @Override
    @Transactional
    public PaymentResponse create(PaymentRequest request){
        EnrollmentEntity enrollment = enrollmentRepository.findById(request.getEnrollmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment not found"));

        if (paymentRepository.existsByEnrollmentId(enrollment.getId())) {
            throw new DuplicateResourceException("Payment already exists for this enrollment");
        }

        BigDecimal price = enrollment.getGroup().getCourse().getPrice();
        BigDecimal discount = request.getDiscount() == null ? BigDecimal.ZERO : request.getDiscount();

        if (discount.compareTo(price) > 0) {
            throw new BusinessException("Discount cannot exceed course price");
        }

        PaymentEntity payment = new PaymentEntity();
        payment.setEnrollment(enrollment);
        payment.setOriginalAmount(price);
        payment.setDiscount(discount);
        payment.setFinalAmount(price.subtract(discount));
        payment.setDueDate(request.getDueDate());

        PaymentEntity saved = paymentRepository.save(payment);
        log.info("Payment {} created for enrollment {}", saved.getId(), enrollment.getId());
        return paymentMapper.toResponse(saved);
    }

    @Override
    @Transactional
    public PaymentResponse pay(Long paymentId, String studentEmail) {
        PaymentEntity payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException("Payment not found"));
        UserEntity student = payment.getEnrollment().getStudent();

        if (!student.getEmail().equals(studentEmail)) {
            throw new AccessDeniedException("You can only pay your own payments");
        }
        if (payment.getStatus() == PaymentStatus.PAID) {
            throw new BusinessException("Payment is already paid");
        }
        if (student.getBalance().compareTo(payment.getFinalAmount()) < 0) {
            throw new BusinessException("Insufficient balance");
        }

        student.setBalance(student.getBalance().subtract(payment.getFinalAmount()));
        payment.setStatus(PaymentStatus.PAID);
        payment.setPaidDate(LocalDate.now());

        userRepository.save(student);
        PaymentEntity saved = paymentRepository.save(payment);
        log.info("Payment {} paid by {}", paymentId, studentEmail);
        return paymentMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PaymentResponse> getMyPayments(String studentEmail) {
        UserEntity student = userRepository.findByEmail(studentEmail)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));
        return paymentRepository.findByEnrollmentStudentId(student.getId()).stream()
                .map(paymentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public BigDecimal topUpBalance(Long studentId, BigDecimal amount) {
        UserEntity student = userRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found"));

        if (student.getRole() != Role.STUDENT) {
            throw new BusinessException("Balance can only be topped up for students");
        }

        student.setBalance(student.getBalance().add(amount));
        userRepository.save(student);
        log.info("Balance of student {} topped up by {}", studentId, amount);
        return student.getBalance();
    }
}
