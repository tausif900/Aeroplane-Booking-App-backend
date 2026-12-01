package com.aeroplaneBooking.Service;

import com.aeroplaneBooking.Dtos.PaymentRequestDto;
import com.aeroplaneBooking.Dtos.PaymentResponseDto;
import com.razorpay.RazorpayException;

public interface PaymentService {

	PaymentResponseDto createOrder(Integer bookingId, Integer userId) throws RazorpayException;

	PaymentResponseDto verifyPayment(Integer userId, PaymentRequestDto request) throws RazorpayException;
}
