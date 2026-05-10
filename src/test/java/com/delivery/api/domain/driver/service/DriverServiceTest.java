package com.delivery.api.domain.driver.service;

import com.delivery.api.domain.driver.entity.Driver;
import com.delivery.api.domain.driver.entity.DriverStatus;
import com.delivery.api.domain.driver.mapper.DriverMapper;
import com.delivery.api.domain.driver.repository.DriverRepository;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.domain.user.repository.UserRepository;
import com.delivery.api.fixture.DriverFixture;
import com.delivery.api.fixture.UserFixture;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("DriverService Tests")
class DriverServiceTest {

    @Mock private DriverRepository driverRepository;
    @Mock private UserRepository userRepository;
    @Mock private DriverMapper driverMapper;

    @InjectMocks
    private DriverService driverService;

    @Test
    @DisplayName("should find nearest available driver within radius")
    void findNearestDriver_success() {
        // Restaurant at Silom (13.7274, 100.5352)
        // Driver is ~0.3km away — within 5km radius
        Driver driver = DriverFixture.anOnlineDriver();
        driver.setCurrentLatitude(13.7300);
        driver.setCurrentLongitude(100.5320);

        when(driverRepository.findOnlineDriversNearby(any(), any(), any(), any()))
                .thenReturn(List.of(driver));

        Optional<Driver> result = driverService.findNearestAvailableDriver(13.7274, 100.5352, 5.0);

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(driver.getId());
    }

    @Test
    @DisplayName("should return empty when no drivers within radius")
    void findNearestDriver_noDrivers() {
        when(driverRepository.findOnlineDriversNearby(any(), any(), any(), any()))
                .thenReturn(List.of());

        Optional<Driver> result = driverService.findNearestAvailableDriver(13.7274, 100.5352, 1.0);

        assertThat(result).isEmpty();
    }

    @Test
    @DisplayName("should set driver status to ONLINE")
    void goOnline_success() {
        User user = UserFixture.aDriver();
        Driver driver = DriverFixture.anOfflineDriver();

        when(userRepository.findByEmail(user.getEmail())).thenReturn(Optional.of(user));
        when(driverRepository.findByUserId(user.getId())).thenReturn(Optional.of(driver));
        when(driverRepository.save(driver)).thenReturn(driver);
        when(driverMapper.toResponse(driver)).thenReturn(null);

        driverService.goOnline(user.getEmail());

        assertThat(driver.getStatus()).isEqualTo(DriverStatus.ONLINE);
        verify(driverRepository).save(driver);
    }
}
