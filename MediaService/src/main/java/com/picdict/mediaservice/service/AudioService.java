package com.picdict.mediaservice.service;

import com.picdict.mediaservice.model.Audio;
import com.picdict.mediaservice.repository.AudioRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class AudioService {
    private final AudioRepository audioRepository;

    @Autowired
    public AudioService(AudioRepository audioRepository) {
        this.audioRepository = audioRepository;
    }

    public List<Audio> getAllAudios() {
        return audioRepository.findAll();
    }

    public Optional<Audio> getAudioById(Long id) {
        return audioRepository.findById(id);
    }

    public Audio saveAudio(Audio audio) {
        return audioRepository.save(audio);
    }

    public void deleteAudio(Long id) {
        audioRepository.deleteById(id);
    }
}
