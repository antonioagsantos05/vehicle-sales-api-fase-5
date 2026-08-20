package br.com.fiap.vehicles.api;
import br.com.fiap.vehicles.api.dto.VehicleDtos;
import br.com.fiap.vehicles.service.VehicleService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController @RequestMapping("/vehicles") public class VehicleController {
 private final VehicleService service; public VehicleController(VehicleService service){this.service=service;}
 @Operation(summary="Cadastra um veículo") @PostMapping public ResponseEntity<VehicleDtos.Response> create(@Valid @RequestBody VehicleDtos.Create request){return ResponseEntity.status(HttpStatus.CREATED).body(VehicleDtos.Response.from(service.create(request)));}
 @Operation(summary="Edita os dados de um veículo") @PatchMapping("/{id}") public VehicleDtos.Response update(@PathVariable Long id,@Valid @RequestBody VehicleDtos.Update request){return VehicleDtos.Response.from(service.update(id,request));}
 @Operation(summary="Lista veículos disponíveis por preço crescente") @GetMapping("/available") public List<VehicleDtos.Response> available(){return service.available().stream().map(VehicleDtos.Response::from).toList();}
 @Operation(summary="Lista veículos vendidos por preço crescente") @GetMapping("/sold") public List<VehicleDtos.Response> sold(){return service.sold().stream().map(VehicleDtos.Response::from).toList();}
}
