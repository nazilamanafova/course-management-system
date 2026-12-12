package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.requestDto.PaymentRequest;
import com.example.coursemanagementsystem.dto.responseDto.PaymentResponse;
import com.example.coursemanagementsystem.entity.EnrollmentEntity;
import com.example.coursemanagementsystem.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.math.BigDecimal;
import java.util.List;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(source = "enrollment.id", target = "enrollmentId")
    PaymentResponse toResponse(PaymentEntity payment);

    List<PaymentResponse> toResponseList(List<PaymentEntity> payments);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "paidDate", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(source = "enrollment", target = "enrollment")
    @Mapping(source = "originalAmount", target = "originalAmount")
    @Mapping(source = "discount", target = "discount")
    @Mapping(source = "finalAmount", target = "finalAmount")
    @Mapping(source = "request.dueDate", target = "dueDate")
    PaymentEntity toEntity(PaymentRequest request, EnrollmentEntity enrollment,
                           BigDecimal originalAmount, BigDecimal discount, BigDecimal finalAmount);
}
