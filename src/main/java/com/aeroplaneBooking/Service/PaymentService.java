package com.aeroplaneBooking.Service;

import com.aeroplaneBooking.Dtos.PaymentResponseDto;
import com.razorpay.RazorpayException;

public interface PaymentService {

	PaymentResponseDto createOrder(Integer bookingId, Integer userId) throws RazorpayException;

}
