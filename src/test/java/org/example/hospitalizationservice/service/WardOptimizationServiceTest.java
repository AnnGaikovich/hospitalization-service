package org.example.hospitalizationservice.service;

import org.example.hospitalizationservice.entity.Ward;
import org.example.hospitalizationservice.enums.GenderType;
import org.example.hospitalizationservice.exception.NoAvailableWardException;
import org.example.hospitalizationservice.repository.WardRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WardOptimizationServiceTest {

    @Mock
    private WardRepository wardRepository;

    @InjectMocks
    private WardOptimizationService optimizationService;

    private Ward ward;

    @BeforeEach
    void setUp() {
        ward = Ward.builder()
                .id(1L)
                .capacity(4)
                .currentOccupancy(2)
                .genderType(GenderType.M)
                .build();
    }

    @Test
    void findOptimalWard_shouldReturnWardWhenAvailable() {
        List<Ward> wards = List.of(ward);
        when(wardRepository.findAll()).thenReturn(wards);

        Ward found = optimizationService.findOptimalWard(GenderType.M, 123L);
        assertNotNull(found);
        assertEquals(1L, found.getId());
    }

    @Test
    void findOptimalWard_shouldThrowNoAvailableWardExceptionWhenNone() {
        when(wardRepository.findAll()).thenReturn(Collections.emptyList());

        assertThrows(NoAvailableWardException.class,
                () -> optimizationService.findOptimalWard(GenderType.M, 123L));
    }
}