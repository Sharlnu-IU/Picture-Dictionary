package com.picdict.mediaservice.repository;

import com.picdict.mediaservice.model.Image;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ImageRepository extends JpaRepository<Image, Long> {
	java.util.List<Image> findByTopicId(Integer topicId);
}
