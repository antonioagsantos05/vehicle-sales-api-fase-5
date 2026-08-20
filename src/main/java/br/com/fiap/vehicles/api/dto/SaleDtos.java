package br.com.fiap.vehicles.api.dto;
import br.com.fiap.vehicles.domain.*;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
public final class SaleDtos {
 private SaleDtos(){}
 public record Reserve(@NotNull Long vehicleId,@NotNull Long buyerId){}
 public record Response(Long id,Long vehicleId,Long buyerId,SaleStatus status,String reservationCode,String paymentCode,Instant reservedAt,Instant reservationExpiresAt,Instant paidAt,Instant completedAt,Instant canceledAt,Instant createdAt,Instant updatedAt){public static Response from(Sale s){return new Response(s.getId(),s.getVehicle().getId(),s.getBuyer().getId(),s.getStatus(),s.getReservationCode(),s.getPaymentCode(),s.getReservedAt(),s.getReservationExpiresAt(),s.getPaidAt(),s.getCompletedAt(),s.getCanceledAt(),s.getCreatedAt(),s.getUpdatedAt());}}
}
