package com.aeroplaneBooking.Dtos;

import java.time.LocalDateTime;

import com.aeroplaneBooking.Enum.PaymentStatus;
import com.aeroplaneBooking.entities.BookingEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PaymentResponseDto {

	private BookingEntity bookingId;

	private Integer amount;

	private String razorpayOrderId;

	private String razorpayKeyId;

	private String currency;

	private PaymentStatus paymentStatus;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;
}
