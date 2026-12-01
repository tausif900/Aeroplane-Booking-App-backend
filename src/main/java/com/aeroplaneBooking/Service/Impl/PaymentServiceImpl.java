package com.aeroplaneBooking.Service.Impl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

import org.json.JSONObject;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.aeroplaneBooking.Dtos.PaymentRequestDto;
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
import com.razorpay.Utils;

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

	@Override
	public PaymentResponseDto verifyPayment(Integer userId, PaymentRequestDto request) throws RazorpayException {
		PaymentEntity paymentEntity = paymentRepository.findByRazorpayOrderId(request.getRazorpayOrderId())
				.orElseThrow(() -> new RuntimeException("Order id not found"));
		BookingEntity bookingEntity = bookingRepository.findById(request.getBookingId())
				.orElseThrow(() -> new RuntimeException("Booking id not found"));
		if (!bookingEntity.getUser().getUserId().equals(userId)) {
			throw new RuntimeException("Unauthorized access");
		}
		if (!paymentEntity.getBookingId().getBookingId().equals(bookingEntity.getBookingId())) {
			throw new RuntimeException("payment doesn't belongs to this booking");
		}
		JSONObject options = new JSONObject();
		options.put("razorpay_order_id", request.getRazorpayOrderId());
		options.put("razorpay_payment_id", request.getRazorpayPaymentId());
		options.put("razorpay_signature", request.getRazorpaySignature());

		if (paymentEntity.getPaymentStatus() == PaymentStatus.SUCCESS) {
			throw new RuntimeException("Payment already verified");
		}

		boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);

		if (!isValid) {
			throw new RuntimeException("Invalid payment signature");
		}

		// 5. Update payment details
		paymentEntity.setRazorpayPaymentId(request.getRazorpayPaymentId());
		paymentEntity.setPaymentStatus(PaymentStatus.SUCCESS);
		paymentEntity.setUpdatedAt(LocalDateTime.now());

		paymentRepository.save(paymentEntity);

		// 6. Update booking payment status
		bookingEntity.setPaymentStatus(PaymentStatus.SUCCESS);
		bookingRepository.save(bookingEntity);

		PaymentResponseDto responseDto = modelMapper.map(paymentEntity, PaymentResponseDto.class);

		return responseDto;
	}

}
