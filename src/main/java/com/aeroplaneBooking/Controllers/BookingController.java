package com.aeroplaneBooking.Controllers;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.aeroplaneBooking.Dtos.BookingRequestDto;
import com.aeroplaneBooking.Dtos.BookingResponseDto;
import com.aeroplaneBooking.Dtos.GetRateDto;
import com.aeroplaneBooking.Service.BookingService;
import com.aeroplaneBooking.entities.UserEntity;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/bookings")
public class BookingController {

	@Autowired
	private BookingService bookingService;

	@PostMapping("/create-booking")
	public ResponseEntity<BookingResponseDto> createBooking(@AuthenticationPrincipal UserEntity user,
			@RequestBody BookingRequestDto request) {
		return new ResponseEntity<BookingResponseDto>(bookingService.createBooking(user.getUserId(), request),
				HttpStatus.CREATED);
	}

	@GetMapping("/get-rate/{flightId}")
	public ResponseEntity<GetRateDto> getRate(@PathVariable String flightId) {
		System.out.println(flightId);
		return ResponseEntity.ok(bookingService.getRate(flightId));
	}

	@GetMapping("/get-booking/{bookingId}")
	public ResponseEntity<BookingResponseDto> getBookingById(@PathVariable Integer bookingId) {
		System.out.println("booking id received: " + bookingId);
		BookingResponseDto bookingById = bookingService.getBookingById(bookingId);
		if (bookingById == null) {
			return ResponseEntity.notFound().build();
		}
		return ResponseEntity.status(HttpStatus.OK).body(bookingById);
	}

	@PostMapping("/confirm-flight-booking/{bookingId}")
	public ResponseEntity<BookingResponseDto> confirmFlightBooking(@AuthenticationPrincipal UserEntity user,
			@PathVariable Integer bookingId) {
		BookingResponseDto confirmFlightBooking = bookingService.confirmFlightBooking(user.getUserId(), bookingId);
		return ResponseEntity.status(HttpStatus.OK).body(confirmFlightBooking);
	}

	@GetMapping("/all-bookings")
	public ResponseEntity<List<BookingResponseDto>> getAllMyBookings(@AuthenticationPrincipal UserEntity user) {
		List<BookingResponseDto> allMyBookings = bookingService.getAllMyBookings(user.getUserId());
		return ResponseEntity.status(HttpStatus.OK).body(allMyBookings);
	}

}
