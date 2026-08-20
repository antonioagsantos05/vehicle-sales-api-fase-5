package br.com.fiap.vehicles.repository;
import br.com.fiap.vehicles.domain.Buyer;
import org.springframework.data.jpa.repository.JpaRepository;
public interface BuyerRepository extends JpaRepository<Buyer,Long>{ boolean existsByCpfOrEmailIgnoreCase(String cpf,String email); }
