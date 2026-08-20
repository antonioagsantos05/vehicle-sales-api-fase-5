package br.com.fiap.vehicles.service;
import br.com.fiap.vehicles.domain.*;
import br.com.fiap.vehicles.repository.SaleRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.List;
@Service public class ReservationExpirationService {
 private final SaleRepository sales; public ReservationExpirationService(SaleRepository sales){this.sales=sales;}
 @Scheduled(fixedDelayString="${app.reservation.expiration-delay}") @Transactional public void expireOverdue(){for(Sale sale:sales.findExpiredForUpdate(List.of(SaleStatus.RESERVED,SaleStatus.PAYMENT_PENDING),Instant.now())){sale.expire();sale.getVehicle().release();}}
}
