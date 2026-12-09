package com.aeroplaneBooking.Service;

import java.util.List;

import com.aeroplaneBooking.Dtos.BookingRequestDto;
import com.aeroplaneBooking.Dtos.BookingResponseDto;
import com.aeroplaneBooking.Dtos.GetRateDto;

public interface BookingService {

	BookingResponseDto createBooking(Integer userId, BookingRequestDto request);

	GetRateDto getRate(String flightId);

	BookingResponseDto getBookingById(Integer bookingId);

	BookingResponseDto confirmFlightBooking(Integer userId, Integer bookingId);

	List<BookingResponseDto> getAllMyBookings(Integer userId);

}
