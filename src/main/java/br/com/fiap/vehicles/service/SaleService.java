package br.com.fiap.vehicles.service;
import br.com.fiap.vehicles.domain.*;
import br.com.fiap.vehicles.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.*;
import java.util.UUID;
@Service public class SaleService {
 private final SaleRepository sales; private final VehicleRepository vehicles; private final BuyerRepository buyers; private final Duration duration;
 public SaleService(SaleRepository sales,VehicleRepository vehicles,BuyerRepository buyers,@Value("${app.reservation.duration}") Duration duration){this.sales=sales;this.vehicles=vehicles;this.buyers=buyers;this.duration=duration;}
 @Transactional public Sale reserve(Long vehicleId,Long buyerId){Buyer buyer=buyers.findById(buyerId).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Comprador não encontrado."));Vehicle vehicle=vehicles.findByIdForUpdate(vehicleId).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Veículo não encontrado."));if(vehicle.getStatus()!=VehicleStatus.AVAILABLE)throw conflict("Veículo não está disponível para reserva.");Instant now=Instant.now();vehicle.reserve();return sales.saveAndFlush(new Sale(vehicle,buyer,code("RES"),now,now.plus(duration)));}
 @Transactional public Sale generatePayment(Long id){Sale s=active(id);expect(s,SaleStatus.RESERVED,"gerar pagamento");s.paymentPending(code("PAY"));return s;}
 @Transactional public Sale confirmPayment(Long id){Sale s=active(id);expect(s,SaleStatus.PAYMENT_PENDING,"confirmar pagamento");s.paid(Instant.now());return s;}
 @Transactional public Sale complete(Long id){Sale s=locked(id);expect(s,SaleStatus.PAID,"concluir a retirada");s.complete(Instant.now());s.getVehicle().sell();return s;}
 @Transactional public Sale cancel(Long id){Sale s=locked(id);if(s.getStatus()==SaleStatus.COMPLETED||s.getStatus()==SaleStatus.CANCELED||s.getStatus()==SaleStatus.EXPIRED)throw conflict("Não é possível cancelar uma venda no status "+s.getStatus()+".");s.cancel(Instant.now());s.getVehicle().release();return s;}
 @Transactional public Sale get(Long id){Sale s=locked(id);expireIfNeeded(s);return s;}
 private Sale active(Long id){Sale s=locked(id);expireIfNeeded(s);return s;}
 private Sale locked(Long id){return sales.findByIdForUpdate(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Venda não encontrada."));}
 private void expireIfNeeded(Sale s){if((s.getStatus()==SaleStatus.RESERVED||s.getStatus()==SaleStatus.PAYMENT_PENDING)&&s.getReservationExpiresAt().isBefore(Instant.now())){s.expire();s.getVehicle().release();}}
 private void expect(Sale s,SaleStatus expected,String action){if(s.getStatus()!=expected)throw conflict("Não é possível "+action+" para venda no status "+s.getStatus()+".");}
 private BusinessException conflict(String message){return new BusinessException(HttpStatus.CONFLICT,message);} private String code(String prefix){return prefix+"-"+UUID.randomUUID().toString().replace("-","").substring(0,10).toUpperCase();}
}
