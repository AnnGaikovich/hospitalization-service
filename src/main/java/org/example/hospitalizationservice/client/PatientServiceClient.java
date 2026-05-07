package org.example.hospitalizationservice.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hospitalizationservice.dto.PatientInfoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class PatientServiceClient {

    private final RestTemplate restTemplate;

    @Value("${app.patient-service.url}")
    private String patientServiceUrl;

    public PatientInfoDTO getPatientInfo(Long patientId) {
        String url = patientServiceUrl + "/api/internal/patients/" + patientId;  // новый путь
        try {
            ResponseEntity<PatientInfoDTO> response = restTemplate.getForEntity(url, PatientInfoDTO.class);
            return response.getBody();
        } catch (Exception e) {
            log.error("Failed to get patient info from Patient Service: {}", e.getMessage());
            throw new RuntimeException("Patient not found or service unavailable");
        }
    }
}