package com.aeroplaneBooking.Dtos;

import java.math.BigDecimal;
import java.util.List;

import com.aeroplaneBooking.Enum.BookingStatus;
import com.aeroplaneBooking.Enum.PaymentStatus;
import com.aeroplaneBooking.entities.PassengerEntity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BookingResponseDto {

	private Integer bookingId;

	private Integer userId;
	
	private String userName;

	private List<PassengerEntity> passenger;

//	flight offer id
	private String flightId;

	private String email;

	private String phoneNumber;

	private BigDecimal totalAmount;

	private String currency;

	private BigDecimal baseAmount;

	private BigDecimal taxAmount;

	private String duffelOrderId;

	private String bookingReference;

	private String originCity;

	private String originCode;

	private String originCountry;

	private String destinationCity;

	private String destinationCode;

	private String destinationCountry;

	private String departureDate;

	private BookingStatus bookingStatus;

	private PaymentStatus paymentStatus;
}

// Field	Example
//originCity	Mumbai
//originCode	BOM
//originCountry	India
//destinationCity	Dubai
//destinationCode	DXB
//destinationCountry	UAE
//departureDate	25 Dec 2026
//totalPassengers	2
//totalAmount	24500
//bookingReference
