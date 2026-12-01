package br.ufrn.poenalista.house;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface HouseRepository extends JpaRepository<House, Long> {

	Optional<House> findFirstByCreatedByIdAndNameOrderByIdAsc(Long createdById, String name);

	@Query("SELECT r.house FROM Resident r WHERE r.user.id = :userId ORDER BY r.joinedAt ASC, r.house.id ASC")
	List<House> findHousesByUserId(Long userId);

}


