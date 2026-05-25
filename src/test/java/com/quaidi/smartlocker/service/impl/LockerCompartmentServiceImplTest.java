package com.quaidi.smartlocker.service.impl;

import com.quaidi.smartlocker.entity.LockerCompartment;
import com.quaidi.smartlocker.mapper.LockerCompartmentMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LockerCompartmentServiceImplTest {

    @Mock
    private LockerCompartmentMapper lockerCompartmentMapper;

    @InjectMocks
    private LockerCompartmentServiceImpl lockerCompartmentService;

    @Test
    void smallPackageShouldPreferSmallThenMediumThenLargeCompartments() {
        LockerCompartment compartment = new LockerCompartment();
        compartment.setId(1L);
        compartment.setCompartmentStatus("AVAILABLE");
        when(lockerCompartmentMapper.findBestAvailableCompartment(eq(Arrays.asList("SMALL", "MEDIUM", "LARGE"))))
                .thenReturn(compartment);
        when(lockerCompartmentMapper.occupyIfAvailable(1L)).thenReturn(1);

        LockerCompartment allocated = lockerCompartmentService.allocateSmartCompartment("SMALL");

        assertEquals("OCCUPIED", allocated.getCompartmentStatus());
        verify(lockerCompartmentMapper).occupyIfAvailable(1L);
    }

    @Test
    void mediumPackageShouldOnlyUseMediumOrLargeCompartments() {
        LockerCompartment compartment = new LockerCompartment();
        compartment.setId(2L);
        compartment.setCompartmentStatus("AVAILABLE");
        when(lockerCompartmentMapper.findBestAvailableCompartment(eq(Arrays.asList("MEDIUM", "LARGE"))))
                .thenReturn(compartment);
        when(lockerCompartmentMapper.occupyIfAvailable(2L)).thenReturn(1);

        lockerCompartmentService.allocateSmartCompartment("MEDIUM");

        verify(lockerCompartmentMapper).findBestAvailableCompartment(Arrays.asList("MEDIUM", "LARGE"));
    }

    @Test
    void allocationShouldRetryWhenCandidateWasOccupiedByConcurrentRequest() {
        LockerCompartment first = new LockerCompartment();
        first.setId(1L);
        first.setCompartmentStatus("AVAILABLE");
        LockerCompartment second = new LockerCompartment();
        second.setId(2L);
        second.setCompartmentStatus("AVAILABLE");
        when(lockerCompartmentMapper.findBestAvailableCompartment(eq(Arrays.asList("LARGE"))))
                .thenReturn(first)
                .thenReturn(second);
        when(lockerCompartmentMapper.occupyIfAvailable(1L)).thenReturn(0);
        when(lockerCompartmentMapper.occupyIfAvailable(2L)).thenReturn(1);

        LockerCompartment allocated = lockerCompartmentService.allocateSmartCompartment("LARGE");

        assertEquals(2L, allocated.getId());
        assertEquals("OCCUPIED", allocated.getCompartmentStatus());
        verify(lockerCompartmentMapper, times(2)).findBestAvailableCompartment(Arrays.asList("LARGE"));
    }
}
