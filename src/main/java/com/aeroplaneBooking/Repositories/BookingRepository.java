package com.aeroplaneBooking.Repositories;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

import com.aeroplaneBooking.Enum.BookingStatus;
import com.aeroplaneBooking.Enum.PaymentStatus;
import com.aeroplaneBooking.entities.BookingEntity;

public interface BookingRepository extends JpaRepository<BookingEntity, Integer> {

	List<BookingEntity> findByUserUserId(Integer userId);

	List<BookingEntity> findByUserUserIdAndBookingStatusAndPaymentStatus(Integer userId, BookingStatus bookingStatus,
			PaymentStatus paymentStatus);

}
