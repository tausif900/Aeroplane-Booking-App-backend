package com.aeroplaneBooking.Controllers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aeroplaneBooking.Dtos.PaymentRequestDto;
import com.aeroplaneBooking.Dtos.PaymentResponseDto;
import com.aeroplaneBooking.Service.PaymentService;
import com.aeroplaneBooking.entities.UserEntity;
import com.razorpay.RazorpayException;

@RestController
@RequestMapping("/payment")
public class PaymentController {

	@Autowired
	private PaymentService paymentService;

	@PostMapping("/create-order/{bookingId}")
	public ResponseEntity<PaymentResponseDto> createOrder(@AuthenticationPrincipal UserEntity user,
			@PathVariable Integer bookingId) throws RazorpayException {
		PaymentResponseDto responseDto = paymentService.createOrder(bookingId, user.getUserId());
		return ResponseEntity.ok(responseDto);
	}

	@PostMapping("/verify-payment")
	public ResponseEntity<PaymentResponseDto> verifyPayment(@AuthenticationPrincipal UserEntity user,
			@RequestBody PaymentRequestDto request) throws RazorpayException {
		PaymentResponseDto verifiedPayment = paymentService.verifyPayment(user.getUserId(), request);
		return ResponseEntity.ok(verifiedPayment);
	}

}
