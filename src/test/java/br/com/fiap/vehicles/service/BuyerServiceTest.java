package br.com.fiap.vehicles.service;

import br.com.fiap.vehicles.api.dto.BuyerDtos;
import br.com.fiap.vehicles.domain.Buyer;
import br.com.fiap.vehicles.repository.BuyerRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import java.time.LocalDate;
import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(org.mockito.junit.jupiter.MockitoExtension.class)
class BuyerServiceTest {
    @Mock BuyerRepository repository;
    BuyerService service;

    @BeforeEach void setUp() { service = new BuyerService(repository); }

    @Test void createsBuyerWithNormalizedData() {
        var request = request("123.456.789-09", "MARIA@EXAMPLE.COM");
        when(repository.save(any(Buyer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Buyer buyer = service.create(request);

        assertThat(buyer.getCpf()).isEqualTo("12345678909");
        assertThat(buyer.getEmail()).isEqualTo("maria@example.com");
        assertThat(buyer.getAddressState()).isEqualTo("SP");
        verify(repository).save(any(Buyer.class));
    }

    @Test void rejectsDuplicateCpfOrEmail() {
        when(repository.existsByCpfOrEmailIgnoreCase(anyString(), anyString())).thenReturn(true);

        assertThatThrownBy(() -> service.create(request("12345678909", "maria@example.com")))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Já existe");
        verify(repository, never()).save(any());
    }

    private BuyerDtos.Create request(String cpf, String email) {
        return new BuyerDtos.Create("Maria Silva", cpf, email, "11999990000",
                LocalDate.of(1990, 5, 20), "Rua A", "10", "São Paulo", "sp", "01234567");
    }
}
