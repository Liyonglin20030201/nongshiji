package com.nongshiji.backend.repository;

import com.nongshiji.backend.entity.SolarTerm;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface SolarTermRepository extends JpaRepository<SolarTerm, Long> {

    List<SolarTerm> findByYearOrderBySequence(Integer year);

    Optional<SolarTerm> findByYearAndName(Integer year, String name);

    @Query("SELECT st FROM SolarTerm st WHERE st.year = :year AND st.date <= :date ORDER BY st.date DESC")
    List<SolarTerm> findByYearAndDateBeforeOrEqualOrderByDateDesc(@Param("year") Integer year, @Param("date") LocalDate date);

    @Query("SELECT st FROM SolarTerm st WHERE st.date >= :date ORDER BY st.date ASC")
    List<SolarTerm> findByDateAfterOrEqualOrderByDateAsc(@Param("date") LocalDate date);
}
