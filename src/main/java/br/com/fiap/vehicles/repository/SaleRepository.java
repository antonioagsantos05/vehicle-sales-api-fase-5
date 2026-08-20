package br.com.fiap.vehicles.repository;
import br.com.fiap.vehicles.domain.*;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.*;
public interface SaleRepository extends JpaRepository<Sale,Long>{
  @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from Sale s join fetch s.vehicle where s.id=:id") Optional<Sale> findByIdForUpdate(@Param("id") Long id);
  @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select s from Sale s join fetch s.vehicle where s.status in :statuses and s.reservationExpiresAt < :now") List<Sale> findExpiredForUpdate(@Param("statuses") Collection<SaleStatus> statuses,@Param("now") Instant now);
}
