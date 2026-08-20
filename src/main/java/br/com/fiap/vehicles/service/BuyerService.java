package br.com.fiap.vehicles.service;
import br.com.fiap.vehicles.api.dto.BuyerDtos;
import br.com.fiap.vehicles.domain.Buyer;
import br.com.fiap.vehicles.repository.BuyerRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service public class BuyerService {
 private final BuyerRepository repository; public BuyerService(BuyerRepository repository){this.repository=repository;}
 @Transactional public Buyer create(BuyerDtos.Create d){String cpf=CpfValidator.normalizeAndValidate(d.cpf());String email=d.email().trim().toLowerCase();if(repository.existsByCpfOrEmailIgnoreCase(cpf,email))throw new BusinessException(HttpStatus.CONFLICT,"Já existe um comprador com este CPF ou e-mail.");return repository.save(new Buyer(d.fullName().trim(),cpf,email,d.phone(),d.birthDate(),d.addressStreet(),d.addressNumber(),d.addressCity(),d.addressState().toUpperCase(),d.addressZipCode()));}
 @Transactional(readOnly=true) public Buyer get(Long id){return repository.findById(id).orElseThrow(()->new BusinessException(HttpStatus.NOT_FOUND,"Comprador não encontrado."));}
}
