package com.picdict.mediaservice.repository;

import com.picdict.mediaservice.model.Audio;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AudioRepository extends JpaRepository<Audio, Long> {
}
