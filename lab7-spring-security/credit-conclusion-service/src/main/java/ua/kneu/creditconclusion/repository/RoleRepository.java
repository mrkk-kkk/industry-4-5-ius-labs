package ua.kneu.creditconclusion.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ua.kneu.creditconclusion.entity.Role;

import java.util.Optional;

public interface RoleRepository extends JpaRepository<Role, Long> {

    Optional<Role> findByName(String name);
}
