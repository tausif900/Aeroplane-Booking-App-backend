package com.aeroplaneBooking.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class PaymentRequestDto {

	private Integer bookingId;

	private String razorpayPaymentId;

	private String razorpayOrderId;

	private String razorpaySignature;
}
