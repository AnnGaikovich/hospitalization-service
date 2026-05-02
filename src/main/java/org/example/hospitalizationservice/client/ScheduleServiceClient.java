package org.example.hospitalizationservice.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hospitalizationservice.dto.DoctorInfoDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@RequiredArgsConstructor
@Slf4j
public class ScheduleServiceClient {

    private final RestTemplate restTemplate;

    @Value("${app.schedule-service.url}")
    private String scheduleServiceUrl;

    public DoctorInfoDTO getDoctorInfo(Long doctorId) {
        String url = scheduleServiceUrl + "/api/doctors/" + doctorId;
        try {
            return restTemplate.getForObject(url, DoctorInfoDTO.class);
        } catch (Exception e) {
            log.error("Failed to get doctor info from Schedule Service: {}", e.getMessage());
            return null; // или выбросить исключение, если врач обязателен
        }
    }
}