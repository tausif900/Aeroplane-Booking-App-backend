package com.aeroplaneBooking.Service.Impl;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.jspecify.annotations.Nullable;
import org.modelmapper.ModelMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import com.aeroplaneBooking.Dtos.BookingRequestDto;
import com.aeroplaneBooking.Dtos.BookingResponseDto;
import com.aeroplaneBooking.Dtos.GetRateDto;
import com.aeroplaneBooking.Dtos.PassengerDto;
import com.aeroplaneBooking.Enum.BookingStatus;
import com.aeroplaneBooking.Enum.PaymentStatus;
import com.aeroplaneBooking.Repositories.BookingRepository;
import com.aeroplaneBooking.Repositories.UserRepository;
import com.aeroplaneBooking.Service.BookingService;
import com.aeroplaneBooking.Service.FlightServie;
import com.aeroplaneBooking.entities.BookingEntity;
import com.aeroplaneBooking.entities.PassengerEntity;
import com.aeroplaneBooking.entities.UserEntity;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class BookingServiceImpl implements BookingService {

	@Autowired
	private UserRepository userRepository;

	@Autowired
	private BookingRepository bookingRepository;

	@Autowired
	private ModelMapper modelMapper;

	@Autowired
	private ObjectMapper objectMapper;

	@Autowired
	private FlightServie flightServie;

	@Autowired
	@Qualifier("exchangeRateRestClient")
	private RestClient exchangeRateRestClient;

	@Autowired
	@Qualifier("restClient")
	private RestClient restClient;

	@Override
	public BookingResponseDto createBooking(Integer userId, BookingRequestDto request) {
		UserEntity user = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("User not found"));

		String flight = flightServie.getFlightById(request.getFlightId());

		BigDecimal amountInINR = null;
		BigDecimal baseAmt = null;
		BigDecimal taxAmt = null;
		String originCity = null;
		String originCode = null;
		String originCountry = null;
		String destinationCity = null;
		String destinationCode = null;
		String destinationCountry = null;
		String departingDate = null;

		try {
			JsonNode root = objectMapper.readTree(flight);
			JsonNode data = root.path("data");
			String totalAmount = data.path("total_amount").stringValue();
			String baseAmount = data.path("base_amount").stringValue();
			String taxAmount = data.path("tax_amount").stringValue();
			originCity = data.get("slices").get(0).get("origin").get("city_name").stringValue();
			originCode = data.get("slices").get(0).get("origin").get("iata_city_code").stringValue();
			originCountry = data.get("slices").get(0).get("origin").get("iata_country_code").stringValue();
			destinationCity = data.get("slices").get(0).get("destination").get("city_name").stringValue();
			destinationCode = data.get("slices").get(0).get("destination").get("iata_city_code").stringValue();
			destinationCountry = data.get("slices").get(0).get("destination").get("iata_country_code").stringValue();
			departingDate = data.get("slices").get(0).get("segments").get(0).get("departing_at").stringValue();
			String totalCurrency = data.path("total_currency").stringValue();
			String exchangeRateResponse = exchangeRateRestClient.get()
					.uri("/v1/latest?base={base}&symbols=INR", totalCurrency).retrieve().body(String.class);

			BigDecimal exchangeRate = objectMapper.readTree(exchangeRateResponse).path("rates").path("INR")
					.decimalValue();

			BigDecimal amount = new BigDecimal(totalAmount);
			amountInINR = amount.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);

			BigDecimal base = new BigDecimal(baseAmount);
			baseAmt = base.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);

			BigDecimal tax = new BigDecimal(taxAmount);
			taxAmt = tax.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
		} catch (Exception e) {
			throw new RuntimeException("Unable to parse Duffel response", e);
		}

		BookingEntity booking = new BookingEntity();
		booking.setFlightId(request.getFlightId());
		booking.setEmail(request.getEmail());
		booking.setPhoneNumber(request.getPhoneNumber());
		booking.setBookingStatus(BookingStatus.PENDING);
		booking.setPaymentStatus(PaymentStatus.PENDING);
		booking.setTotalAmount(amountInINR);
		booking.setCurrency("INR");
		booking.setUser(user);
		booking.setOriginCity(originCity);
		booking.setOriginCode(originCode);
		booking.setOriginCountry(originCountry);
		booking.setDestinationCity(destinationCity);
		booking.setDestinationCode(destinationCode);
		booking.setDestinationCountry(destinationCountry);
		booking.setDepartureDate(departingDate);
		List<PassengerDto> passenger = request.getPassenger();

		for (PassengerDto passengerDto : passenger) {
			PassengerEntity p = new PassengerEntity();
			p.setFirstName(passengerDto.getFirstName());
			p.setLastName(passengerDto.getLastName());
			p.setGender(passengerDto.getGender());
			if ("male".equals(passengerDto.getGender())) {
				p.setTitle("mr");
			} else if ("female".equals(passengerDto.getGender())) {
				p.setTitle("mrs");
			}
			p.setDateOfBirth(passengerDto.getDateOfBirth());
			p.setPassportNumber(passengerDto.getPassportNumber());
			p.setPassportExpiryDate(passengerDto.getPassportExpiryDate());
			p.setNationality(passengerDto.getNationality());
			p.setBooking(booking);
			booking.getPassenger().add(p);
		}

		BookingEntity savedBooking = bookingRepository.save(booking);

		BookingResponseDto responseDto = modelMapper.map(savedBooking, BookingResponseDto.class);
		responseDto.setUserId(savedBooking.getUser().getUserId());
		responseDto.setTotalAmount(savedBooking.getTotalAmount());
		responseDto.setCurrency(savedBooking.getCurrency());
		responseDto.setBaseAmount(baseAmt);
		responseDto.setTaxAmount(taxAmt);
		responseDto.setUserName(user.getName());

		return responseDto;
	}

	@Override
	public GetRateDto getRate(String flightId) {

		String flight = flightServie.getFlightById(flightId);

		BigDecimal amountInINR = null;
		BigDecimal baseAmt = null;
		BigDecimal taxAmt = null;

		try {
			JsonNode root = objectMapper.readTree(flight);
			JsonNode data = root.path("data");
			String totalAmount = data.path("total_amount").stringValue();
			String baseAmount = data.path("base_amount").stringValue();
			String taxAmount = data.path("tax_amount").stringValue();
			String totalCurrency = data.path("total_currency").stringValue();
			String exchangeRateResponse = exchangeRateRestClient.get()
					.uri("/v1/latest?base={base}&symbols=INR", totalCurrency).retrieve().body(String.class);

			BigDecimal exchangeRate = objectMapper.readTree(exchangeRateResponse).path("rates").path("INR")
					.decimalValue();

			BigDecimal amount = new BigDecimal(totalAmount);
			amountInINR = amount.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);

			BigDecimal base = new BigDecimal(baseAmount);
			baseAmt = base.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);

			BigDecimal tax = new BigDecimal(taxAmount);
			taxAmt = tax.multiply(exchangeRate).setScale(2, RoundingMode.HALF_UP);
		} catch (Exception e) {
			throw new RuntimeException("Unable to parse Duffel response", e);
		}

		GetRateDto response = new GetRateDto();
		response.setBaseAmount(baseAmt);
		response.setTaxAmount(taxAmt);
		response.setTotalAmount(amountInINR);

		return response;
	}

	@Override
	public BookingResponseDto getBookingById(Integer bookingId) {
		System.out.println("Enter in booking service");
		Optional<BookingEntity> booking = bookingRepository.findById(bookingId);
		if (booking.isEmpty()) {
			return null;
		}
		BookingEntity bookingEntity = booking.get();
		BookingResponseDto responseDto = modelMapper.map(bookingEntity, BookingResponseDto.class);
		return responseDto;
	}

	@Override
	public BookingResponseDto confirmFlightBooking(Integer userId, Integer bookingId) {

//		Fetching booking entity from Database
		BookingEntity bookingEntity = bookingRepository.findById(bookingId)
				.orElseThrow(() -> new RuntimeException("Booking not Found"));

//		Checking User is valid or not
		boolean isValidUser = bookingEntity.getUser().getUserId().equals(userId);

		if (!isValidUser) {
			throw new RuntimeException("Unauthorised Access");
		}

//		if any one condition gets true , it will throw an error 
		if (!bookingEntity.getPaymentStatus().equals(PaymentStatus.SUCCESS)
				|| !bookingEntity.getBookingStatus().equals(BookingStatus.PENDING)) {
			throw new RuntimeException("Booking confirmation rejected: Invalid payment or booking status.");
		}

//		fetch flight by flightId
		String flightById = flightServie.getFlightById(bookingEntity.getFlightId());

//		converting String into Java Object
		ObjectMapper objectMapper = new ObjectMapper();
		JsonNode root = objectMapper.readTree(flightById);
		JsonNode flightData = root.get("data");
		JsonNode passengersArray = flightData.get("passengers");

		List<String> duffelPassengerIds = new ArrayList<String>();

		for (JsonNode passenger : passengersArray) {
			String passengerId = passenger.get("id").asString();
			JsonNode passengerType = passenger.get("type");

			duffelPassengerIds.add(passengerId);
		}

		List<PassengerEntity> passengers = bookingEntity.getPassenger();

		if (passengers.size() != duffelPassengerIds.size()) {
			throw new RuntimeException("Passenger count mismatch");
		}

		List<Map<String, Object>> duffelPassenger = new ArrayList<>();

		for (int i = 0; i < passengers.size(); i++) {
			PassengerEntity passengerEntity = passengers.get(i);
			String duffelPassengerId = duffelPassengerIds.get(i);

			Map<String, Object> duffelPasng = new HashMap<>();
			duffelPasng.put("id", duffelPassengerId);
			duffelPasng.put("given_name", passengerEntity.getFirstName());
			duffelPasng.put("family_name", passengerEntity.getLastName());
			duffelPasng.put("born_on", passengerEntity.getDateOfBirth().toString());
			duffelPasng.put("email", passengerEntity.getBooking().getEmail());
			duffelPasng.put("phone_number", "+91" + passengerEntity.getBooking().getPhoneNumber());
			duffelPasng.put("title", passengerEntity.getTitle());
			if ("mr".equals(passengerEntity.getTitle())) {
				duffelPasng.put("gender", "m");
			} else if ("mrs".equals(passengerEntity.getTitle())) {
				duffelPasng.put("gender", "f");
			}
			duffelPassenger.add(duffelPasng);
		}

		Map<String, Object> orderData = new HashMap<>();

		orderData.put("selected_offers", List.of(bookingEntity.getFlightId()));
		orderData.put("passengers", duffelPassenger);

		Map<String, Object> requestBody = new HashMap<>();
		requestBody.put("data", orderData);

		String totalAmount = flightData.get("total_amount").asString();
		String totalCurrency = flightData.get("total_currency").asString();

		Map<String, Object> payment = new HashMap<>();

		payment.put("type", "balance");
		payment.put("amount", totalAmount);
		payment.put("currency", totalCurrency);

		List<Map<String, Object>> payments = new ArrayList<>();
		payments.add(payment);

		orderData.put("payments", payments);
		orderData.put("type", "instant");

		String response = restClient.post().uri("/air/orders").contentType(MediaType.APPLICATION_JSON).body(requestBody)
				.retrieve().body(String.class);

		String duffelOrderId = objectMapper.readTree(response).get("data").get("id").asString();
		String bookingReference = objectMapper.readTree(response).get("data").get("booking_reference").asString();

		bookingEntity.setDuffelOrderId(duffelOrderId);
		bookingEntity.setBookingReference(bookingReference);
		bookingEntity.setBookingStatus(BookingStatus.CONFIRMED);

		bookingRepository.save(bookingEntity);

		BookingResponseDto responseDto = modelMapper.map(bookingEntity, BookingResponseDto.class);

		return responseDto;
	}

	@Override
	public List<BookingResponseDto> getAllMyBookings(Integer userId) {
		List<BookingEntity> listOfMyBookings = bookingRepository.findByUserUserIdAndBookingStatusAndPaymentStatus(
				userId, BookingStatus.CONFIRMED, PaymentStatus.SUCCESS);
		List<BookingResponseDto> responseDto = listOfMyBookings.stream()
				.map((b) -> modelMapper.map(b, BookingResponseDto.class)).toList();
		return responseDto;
	}

}
