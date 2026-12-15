package at.spengergasse.workout.persistence;

import at.spengergasse.workout.domain.models.Account;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AccountRepository extends JpaRepository<Account, Long> {
}
