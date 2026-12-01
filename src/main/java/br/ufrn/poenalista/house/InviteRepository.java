package br.ufrn.poenalista.house;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

public interface InviteRepository extends JpaRepository<Invite, Long> {

	Optional<Invite> findByCode(String code);

}
