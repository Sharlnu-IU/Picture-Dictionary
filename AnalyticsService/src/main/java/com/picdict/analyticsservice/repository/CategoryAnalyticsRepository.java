package com.picdict.analyticsservice.repository;

import com.picdict.analyticsservice.entity.CategoryAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CategoryAnalyticsRepository extends JpaRepository<CategoryAnalytics, Long> {

    Optional<CategoryAnalytics> findByCategoryId(Long categoryId);

    List<CategoryAnalytics> findTop10ByOrderByViewCountDesc();

    List<CategoryAnalytics> findAllByOrderByViewCountDesc();
}
