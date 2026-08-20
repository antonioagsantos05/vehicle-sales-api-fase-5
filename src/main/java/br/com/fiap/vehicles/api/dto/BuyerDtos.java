package br.com.fiap.vehicles.api.dto;
import br.com.fiap.vehicles.domain.Buyer;
import jakarta.validation.constraints.*;
import java.time.*;
public final class BuyerDtos {
 private BuyerDtos(){}
 public record Create(@NotBlank @Size(max=150) String fullName,@NotBlank String cpf,@NotBlank @Email String email,@NotBlank @Size(max=20) String phone,@NotNull @Past LocalDate birthDate,@NotBlank String addressStreet,@NotBlank String addressNumber,@NotBlank String addressCity,@NotBlank @Pattern(regexp="[A-Za-z]{2}") String addressState,@NotBlank @Pattern(regexp="\\d{8}") String addressZipCode){}
 public record Response(Long id,String fullName,String cpf,String email,String phone,LocalDate birthDate,String addressStreet,String addressNumber,String addressCity,String addressState,String addressZipCode,Instant createdAt,Instant updatedAt){public static Response from(Buyer b){return new Response(b.getId(),b.getFullName(),mask(b.getCpf()),b.getEmail(),b.getPhone(),b.getBirthDate(),b.getAddressStreet(),b.getAddressNumber(),b.getAddressCity(),b.getAddressState(),b.getAddressZipCode(),b.getCreatedAt(),b.getUpdatedAt());} private static String mask(String cpf){return "***.***.***-"+cpf.substring(9);}}
}
