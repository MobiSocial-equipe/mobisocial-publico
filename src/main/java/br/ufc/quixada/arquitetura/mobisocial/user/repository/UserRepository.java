package br.ufc.quixada.arquitetura.mobisocial.user.repository;

import br.ufc.quixada.arquitetura.mobisocial.user.model.User;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    boolean existsByEmail(String email);

    Optional<User> findByEmail(String email);
}
