package com.restaurante.comidasrapidas_api.repository;

import com.restaurante.comidasrapidas_api.model.CierreCaja;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface CierreCajaRepository extends JpaRepository<CierreCaja, Long> {
    boolean existsByFechaCaja(LocalDate fechaCaja);
    List<CierreCaja> findAllByOrderByFechaCajaDesc();
}