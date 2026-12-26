package com.base.repository;

import com.base.entity.Mood;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MoodRepository extends JpaRepository<Mood, UUID> {
    List<Mood> findByActiveTrueOrderByDisplayOrderAsc();
}
