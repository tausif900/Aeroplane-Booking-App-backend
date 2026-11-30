package com.aeroplaneBooking.entities;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.aeroplaneBooking.Enum.PaymentStatus;

import jakarta.annotation.Generated;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Entity
public class PaymentEntity {

	@Id
	@GeneratedValue(strategy = GenerationType.AUTO)
	private Integer paymentId;

	@ManyToOne
	private BookingEntity bookingId;

	private String razorpayOrderId;

	private String razorpayPaymentId;

	private Integer amount;

	private String currency;

	@Enumerated(EnumType.STRING)
	private PaymentStatus paymentStatus;

	private LocalDateTime createdAt;

	private LocalDateTime updatedAt;

}
