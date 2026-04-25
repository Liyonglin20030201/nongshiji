package com.nongshiji.backend.repository;

import com.nongshiji.backend.entity.FarmingAdvice;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FarmingAdviceRepository extends JpaRepository<FarmingAdvice, Long> {

    @Query("SELECT fa FROM FarmingAdvice fa WHERE fa.solarTerm = :solarTerm AND (fa.province = :province OR fa.province IS NULL) AND (fa.city = :city OR fa.city IS NULL) ORDER BY fa.province DESC, fa.city DESC")
    List<FarmingAdvice> findBySolarTermAndProvinceAndCity(@Param("solarTerm") String solarTerm, @Param("province") String province, @Param("city") String city);

    List<FarmingAdvice> findBySolarTermOrderByCreatedAtDesc(String solarTerm);
}
