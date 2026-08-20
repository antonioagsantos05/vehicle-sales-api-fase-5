package br.com.fiap.vehicles.service;
import br.com.fiap.vehicles.api.dto.VehicleDtos;
import br.com.fiap.vehicles.domain.*;
import br.com.fiap.vehicles.repository.VehicleRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
@Service public class VehicleService {
 private final VehicleRepository repository; private final ReservationExpirationService expiration;
 public VehicleService(VehicleRepository repository,ReservationExpirationService expiration){this.repository=repository;this.expiration=expiration;}
 @Transactional public Vehicle create(VehicleDtos.Create d){return repository.save(new Vehicle(d.brand(),d.model(),d.year(),d.color(),d.price()));}
 @Transactional public Vehicle update(Long id,VehicleDtos.Update d){Vehicle v=repository.findByIdForUpdate(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Veículo não encontrado."));v.update(d.brand(),d.model(),d.year(),d.color(),d.price());return v;}
 public List<Vehicle> available(){expiration.expireOverdue();return repository.findByStatusOrderByPriceAsc(VehicleStatus.AVAILABLE);}
 @Transactional(readOnly=true) public List<Vehicle> sold(){return repository.findByStatusOrderByPriceAsc(VehicleStatus.SOLD);}
}
