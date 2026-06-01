package com.picdict.analyticsservice.repository;

import com.picdict.analyticsservice.entity.TopicAnalytics;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TopicAnalyticsRepository extends JpaRepository<TopicAnalytics, Long> {

    Optional<TopicAnalytics> findByTopicId(Long topicId);

    List<TopicAnalytics> findTop10ByOrderByViewCountDesc();

    List<TopicAnalytics> findAllByOrderByViewCountDesc();

    List<TopicAnalytics> findByCategoryIdOrderByViewCountDesc(Long categoryId);
}
