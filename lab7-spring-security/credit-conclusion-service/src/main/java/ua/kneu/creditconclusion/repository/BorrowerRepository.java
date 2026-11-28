package ua.kneu.creditconclusion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.kneu.creditconclusion.entity.Borrower;

import java.util.List;
import java.util.Optional;

public interface BorrowerRepository extends JpaRepository<Borrower, Long> {

    List<Borrower> findByNameContainingIgnoreCaseOrEdrpouContainingOrderByName(String name, String edrpou);

    Optional<Borrower> findByEdrpou(String edrpou);
}
