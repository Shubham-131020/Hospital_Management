package com.clinics.assistant.service;

import com.clinics.assistant.model.Assistant;
//import com.clinics.common.DTO.request.outer.doctor.*;
import com.clinics.common.DTO.request.outer.*;
import com.clinics.common.DTO.request.outer.doctor.EditAssistantDTO;
import com.clinics.common.DTO.request.outer.doctor.RegisterAssistantDTO;
import com.clinics.common.DTO.response.outer.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.UUID;

public interface AssistantService {

    List<AssistantResponseDTO> getAllDTO();
    AssistantResponseDTO getDTOByUUID(UUID assistantUUID);
    Assistant getByUUID(UUID assistantUUID);
    AssistantResponseDTO save(RegisterAssistantDTO registerAssistantDTO, HttpServletRequest request);
    void edit(EditAssistantDTO editAssistantDTODTO, UUID uuid, HttpServletRequest request);
    void delete(UUID uuid);
}
