package com.goldenlife.backend.modules.payment.repository;

import com.goldenlife.backend.modules.payment.entity.PaymentMethod;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PaymentMethodRepository extends JpaRepository<PaymentMethod, Long> {

    List<PaymentMethod> findByActiveTrueOrderByDisplayOrderAscMethodNameAsc();

    List<PaymentMethod> findAllByOrderByDisplayOrderAscMethodNameAsc();

    Optional<PaymentMethod> findByMethodCodeIgnoreCase(String methodCode);
}
