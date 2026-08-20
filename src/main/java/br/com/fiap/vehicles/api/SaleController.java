package br.com.fiap.vehicles.api;
import br.com.fiap.vehicles.api.dto.SaleDtos;
import br.com.fiap.vehicles.service.SaleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/sales") public class SaleController {
 private final SaleService service; public SaleController(SaleService service){this.service=service;}
 @Operation(summary="Reserva um veículo") @PostMapping("/reserve") public ResponseEntity<SaleDtos.Response> reserve(@Valid @RequestBody SaleDtos.Reserve r){return ResponseEntity.status(HttpStatus.CREATED).body(SaleDtos.Response.from(service.reserve(r.vehicleId(),r.buyerId())));}
 @Operation(summary="Gera o código de pagamento") @PostMapping("/{id}/generate-payment") public SaleDtos.Response payment(@PathVariable Long id){return SaleDtos.Response.from(service.generatePayment(id));}
 @Operation(summary="Confirma o pagamento") @PostMapping("/{id}/confirm-payment") public SaleDtos.Response confirm(@PathVariable Long id){return SaleDtos.Response.from(service.confirmPayment(id));}
 @Operation(summary="Conclui a retirada e baixa o estoque") @PostMapping("/{id}/complete") public SaleDtos.Response complete(@PathVariable Long id){return SaleDtos.Response.from(service.complete(id));}
 @Operation(summary="Cancela a venda e libera o veículo") @PostMapping("/{id}/cancel") public SaleDtos.Response cancel(@PathVariable Long id){return SaleDtos.Response.from(service.cancel(id));}
 @Operation(summary="Consulta uma venda") @GetMapping("/{id}") public SaleDtos.Response get(@PathVariable Long id){return SaleDtos.Response.from(service.get(id));}
}
