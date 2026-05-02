package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class OptimizationService {
    private final WardRepository wardRepository;

    /**
     * Подбирает оптимальную палату для пациента по полу.
     */
    public Ward findOptimalWard(String gender, Long doctorId) {
        List<Ward> availableWards = wardRepository.findAll().stream()
                .filter(ward -> ward.getCurrentOccupancy() < ward.getCapacity())
                .filter(ward -> ward.getGenderType().equals(gender))
                .sorted(Comparator.comparingInt(Ward::getCurrentOccupancy))
                .collect(Collectors.toList());

        if (availableWards.isEmpty()) {
            log.warn("No available ward for gender: {}", gender);
            return null;
        }
        return availableWards.get(0);
    }

    /**
     * Запуск глобальной оптимизации нагрузки на палаты (можно реализовать перераспределение).
     */
    public void optimizeWards() {
        // Здесь можно реализовать алгоритм перераспределения пациентов
        log.info("Global wards optimization executed");
    }
}