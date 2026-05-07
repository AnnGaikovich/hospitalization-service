package org.example.hospitalizationservice.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
import org.example.hospitalizationservice.exception.NoAvailableWardException;
import org.example.hospitalizationservice.repository.WardRepository;
import org.springframework.stereotype.Service;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class WardOptimizationService {
    private final WardRepository wardRepository;

    public Ward findOptimalWard(GenderType gender, Long doctorId) {
        List<Ward> availableWards = wardRepository.findAll().stream()
                .filter(ward -> ward.getCurrentOccupancy() < ward.getCapacity())
                .filter(ward -> ward.getGenderType() == gender)
                .sorted(Comparator.comparingInt(Ward::getCurrentOccupancy))
                .collect(Collectors.toList());

        if (availableWards.isEmpty()) {
            throw new NoAvailableWardException("Нет свободных палат для пациентов пола '" + gender + "'. Попробуйте позже или обратитесь к администратору.");
        }
        return availableWards.get(0);
    }

}