package br.com.fiap.vehicles.api;
import br.com.fiap.vehicles.api.dto.BuyerDtos;
import br.com.fiap.vehicles.service.BuyerService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/buyers") public class BuyerController {
 private final BuyerService service; public BuyerController(BuyerService service){this.service=service;}
 @Operation(summary="Cadastra um comprador") @PostMapping public ResponseEntity<BuyerDtos.Response> create(@Valid @RequestBody BuyerDtos.Create request){return ResponseEntity.status(HttpStatus.CREATED).body(BuyerDtos.Response.from(service.create(request)));}
 @Operation(summary="Consulta um comprador") @GetMapping("/{id}") public BuyerDtos.Response get(@PathVariable Long id){return BuyerDtos.Response.from(service.get(id));}
}
