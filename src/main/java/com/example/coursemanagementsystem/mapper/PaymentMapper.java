package com.example.coursemanagementsystem.mapper;

import com.example.coursemanagementsystem.dto.responseDto.PaymentResponse;
import com.example.coursemanagementsystem.entity.PaymentEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface PaymentMapper {

    @Mapping(source = "enrollment.id", target = "enrollmentId")
    PaymentResponse toResponse(PaymentEntity payment);
}
