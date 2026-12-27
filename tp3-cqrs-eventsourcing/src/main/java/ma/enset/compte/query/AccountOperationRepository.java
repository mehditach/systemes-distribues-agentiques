package ma.enset.compte.query;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountOperationRepository extends JpaRepository<AccountOperation, Long> {
    List<AccountOperation> findByCompteIdOrderById(String compteId);
}
