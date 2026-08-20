package br.com.fiap.vehicles.service;

import br.com.fiap.vehicles.domain.*;
import br.com.fiap.vehicles.repository.*;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.*;
import java.util.Optional;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class SaleServiceTest {
    @Mock SaleRepository sales;
    @Mock VehicleRepository vehicles;
    @Mock BuyerRepository buyers;
    SaleService service;

    @BeforeEach void setUp() { service = new SaleService(sales, vehicles, buyers, Duration.ofMinutes(30)); }

    @Test void reservesAvailableVehicleForRegisteredBuyer() {
        Buyer buyer = buyer(1L);
        Vehicle vehicle = vehicle(10L);
        when(buyers.findById(1L)).thenReturn(Optional.of(buyer));
        when(vehicles.findByIdForUpdate(10L)).thenReturn(Optional.of(vehicle));
        when(sales.saveAndFlush(any(Sale.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Sale sale = service.reserve(10L, 1L);

        assertThat(vehicle.getStatus()).isEqualTo(VehicleStatus.RESERVED);
        assertThat(sale.getStatus()).isEqualTo(SaleStatus.RESERVED);
        assertThat(sale.getReservationCode()).startsWith("RES-");
        assertThat(sale.getReservationExpiresAt()).isAfter(sale.getReservedAt());
    }

    @Test void rejectsReservationForUnregisteredBuyer() {
        when(buyers.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.reserve(10L, 99L))
                .isInstanceOf(BusinessException.class)
                .hasMessage("Comprador não encontrado.");
        verifyNoInteractions(vehicles, sales);
    }

    @Test void rejectsReservationWhenVehicleIsUnavailable() {
        Buyer buyer = buyer(1L);
        Vehicle vehicle = vehicle(10L);
        vehicle.reserve();
        when(buyers.findById(1L)).thenReturn(Optional.of(buyer));
        when(vehicles.findByIdForUpdate(10L)).thenReturn(Optional.of(vehicle));

        assertThatThrownBy(() -> service.reserve(10L, 1L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não está disponível");
        verify(sales, never()).saveAndFlush(any());
    }

    @Test void rejectsPaymentConfirmationBeforeCodeGeneration() {
        Sale sale = new Sale(vehicle(10L), buyer(1L), "RES-123", Instant.now(), Instant.now().plusSeconds(60));
        ReflectionTestUtils.setField(sale, "id", 5L);
        when(sales.findByIdForUpdate(5L)).thenReturn(Optional.of(sale));

        assertThatThrownBy(() -> service.confirmPayment(5L))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("status RESERVED");
    }

    private Buyer buyer(Long id) {
        Buyer buyer = new Buyer("Maria", "12345678909", "maria@example.com", "11999",
                LocalDate.of(1990, 1, 1), "Rua A", "1", "São Paulo", "SP", "01234567");
        ReflectionTestUtils.setField(buyer, "id", id);
        return buyer;
    }

    private Vehicle vehicle(Long id) {
        Vehicle vehicle = new Vehicle("VW", "Gol", 2020, "Prata", new BigDecimal("50000"));
        ReflectionTestUtils.setField(vehicle, "id", id);
        return vehicle;
    }
}
