package at.spengergasse.workout.persistence;

import at.spengergasse.workout.domain.models.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
}
