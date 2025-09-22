package com.clinics.assistant.repositorie;

import com.clinics.assistant.model.Assistant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface AssistantRepository extends JpaRepository<Assistant, Long> {
	Optional<Assistant> findByAssistantUUID(UUID uuid);
	boolean existsByAssistantUUID(UUID uuid);
	void deleteByAssistantUUID(UUID uuid);
	//List<Assistant> findAllByMedicalUnitsUUID(UUID medicalUnitesUUID);
}
