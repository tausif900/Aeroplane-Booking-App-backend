package com.aeroplaneBooking.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.aeroplaneBooking.entities.PaymentEntity;

public interface PaymentRepository extends JpaRepository<PaymentEntity, Integer> {

}
