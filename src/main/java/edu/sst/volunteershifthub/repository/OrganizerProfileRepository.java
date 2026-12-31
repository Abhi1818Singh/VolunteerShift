package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.OrganizerProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

public interface OrganizerProfileRepository extends JpaRepository<OrganizerProfile, Long> {

    Optional<OrganizerProfile> findByEmailIgnoreCase(String email);

    @Query("SELECT DISTINCT p FROM OrganizerProfile p JOIN p.causes c WHERE LOWER(c) = LOWER(:tag)")
    Page<OrganizerProfile> findDistinctByTag(@Param("tag") String tag, Pageable pageable);
}
