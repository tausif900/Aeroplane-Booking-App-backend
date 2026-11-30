package com.aeroplaneBooking.Service.Impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.aeroplaneBooking.Dtos.PaymentResponseDto;
import com.aeroplaneBooking.Enum.BookingStatus;
import com.aeroplaneBooking.Enum.PaymentStatus;
import com.aeroplaneBooking.Repositories.BookingRepository;
import com.aeroplaneBooking.Repositories.PaymentRepository;
import com.aeroplaneBooking.Service.PaymentService;
import com.aeroplaneBooking.entities.BookingEntity;
import com.aeroplaneBooking.entities.PaymentEntity;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;

@Service
public class PaymentServiceImpl implements PaymentService {

	@Value("${razorpay.key.id}")
	private String razorpayKeyId;

	@Value("${razorpay.key.secret}")
	private String razorpayKeySecret;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private PaymentRepository paymentRepository;

	@Override
	public PaymentResponseDto createOrder(Integer bookingId, Integer userId) throws RazorpayException {
		BookingEntity booking = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new RuntimeException("Booking not Found"));
		if (!booking.getUser().getUserId().equals(userId)) {
			throw new RuntimeException("Unauthorized booking access");
		}
		if (booking.getPaymentStatus() == PaymentStatus.SUCCESS) {
			throw new RuntimeException("Payment Already done");
		}
		if (booking.getBookingStatus() == BookingStatus.CONFIRMED) {
			throw new RuntimeException("Booking Already confirmed");
		}

		RazorpayClient razorpay = new RazorpayClient(razorpayKeyId, razorpayKeySecret);

		Long amountInPaise = booking.getTotalAmount().multiply(new BigDecimal("100")).longValueExact();

		JSONObject orderRequest = new JSONObject();
		orderRequest.put("amount", amountInPaise);
		orderRequest.put("currency", "INR");
		orderRequest.put("receipt", "booking_" + bookingId);

		Order razorpayOrder = razorpay.orders.create(orderRequest);

		String razorpayOrderId = razorpayOrder.get("id");
		Integer amount = razorpayOrder.get("amount");
		String currency = razorpayOrder.get("currency");

		PaymentEntity payment = new PaymentEntity();
		payment.setAmount(amount);
		payment.setBookingId(booking);
		payment.setRazorpayOrderId(razorpayOrderId);
		payment.setCurrency(currency);
		payment.setCreatedAt(LocalDateTime.now());
		payment.setUpdatedAt(LocalDateTime.now());
		payment.setRazorpayOrderId(razorpayOrderId);
		payment.setPaymentStatus(PaymentStatus.CREATED);

		PaymentEntity paymentEntity = paymentRepository.save(payment);

		PaymentResponseDto responseDto = modelMapper.map(paymentEntity, PaymentResponseDto.class);

		responseDto.setRazorpayKeyId(razorpayKeyId);

		return responseDto;
	}

}
