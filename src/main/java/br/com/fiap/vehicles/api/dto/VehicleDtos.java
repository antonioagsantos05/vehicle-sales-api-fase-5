package br.com.fiap.vehicles.api.dto;
import br.com.fiap.vehicles.domain.*;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.Instant;
public final class VehicleDtos {
 private VehicleDtos(){}
 public record Create(@NotBlank String brand,@NotBlank String model,@NotNull @Min(1900) @Max(2100) Integer year,@NotBlank String color,@NotNull @DecimalMin(value="0.0",inclusive=false) BigDecimal price){}
 public record Update(String brand,String model,@Min(1900) @Max(2100) Integer year,String color,@DecimalMin(value="0.0",inclusive=false) BigDecimal price){}
 public record Response(Long id,String brand,String model,Integer year,String color,BigDecimal price,VehicleStatus status,Instant createdAt,Instant updatedAt){public static Response from(Vehicle v){return new Response(v.getId(),v.getBrand(),v.getModel(),v.getYear(),v.getColor(),v.getPrice(),v.getStatus(),v.getCreatedAt(),v.getUpdatedAt());}}
}
