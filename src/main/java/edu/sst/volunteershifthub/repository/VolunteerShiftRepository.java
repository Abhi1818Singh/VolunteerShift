package edu.sst.volunteershifthub.repository;

import edu.sst.volunteershifthub.entity.VolunteerShift;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface VolunteerShiftRepository extends JpaRepository<VolunteerShift, Long> {

    @Query("SELECT DISTINCT s FROM VolunteerShift s JOIN s.causeTags t WHERE LOWER(t) = LOWER(:tag)")
    Page<VolunteerShift> findDistinctByTag(@Param("tag") String tag, Pageable pageable);

    Page<VolunteerShift> findByOwner_Id(Long ownerId, Pageable pageable);
}
