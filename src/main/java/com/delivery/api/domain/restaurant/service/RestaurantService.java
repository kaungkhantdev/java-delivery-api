package com.delivery.api.domain.restaurant.service;

import com.delivery.api.domain.restaurant.dto.request.CreateRestaurantRequest;
import com.delivery.api.domain.restaurant.dto.response.RestaurantResponse;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.restaurant.entity.RestaurantStatus;
import com.delivery.api.domain.restaurant.mapper.RestaurantMapper;
import com.delivery.api.domain.restaurant.repository.RestaurantRepository;
import com.delivery.api.domain.user.entity.User;
import com.delivery.api.domain.user.repository.UserRepository;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import com.delivery.api.shared.util.GeoUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RestaurantService {

    private final RestaurantRepository restaurantRepository;
    private final UserRepository userRepository;
    private final RestaurantMapper mapper;

    private static final double LAT_PER_KM = 1.0 / 111.0;
    private static final double LNG_PER_KM = 1.0 / 111.0;

    public Page<RestaurantResponse> getActiveRestaurants(Pageable pageable) {
        return restaurantRepository.findByStatus(RestaurantStatus.ACTIVE, pageable)
                .map(mapper::toResponse);
    }

    public Page<RestaurantResponse> searchRestaurants(String keyword, Pageable pageable) {
        return restaurantRepository.searchByName(keyword, pageable).map(mapper::toResponse);
    }

    /**
     * Returns nearby active restaurants sorted by distance from the user.
     */
    public List<RestaurantResponse> getNearby(double userLat, double userLng, double radiusKm) {
        double latDelta = radiusKm * LAT_PER_KM;
        double lngDelta = radiusKm * LNG_PER_KM;

        return restaurantRepository
                .findNearby(userLat - latDelta, userLat + latDelta,
                        userLng - lngDelta, userLng + lngDelta)
                .stream()
                .map(r -> {
                    RestaurantResponse response = mapper.toResponse(r);
                    double dist = GeoUtils.distanceKm(userLat, userLng, r.getLatitude(), r.getLongitude());
                    return RestaurantResponse.builder()
                            .id(response.getId())
                            .name(response.getName())
                            .description(response.getDescription())
                            .address(response.getAddress())
                            .latitude(response.getLatitude())
                            .longitude(response.getLongitude())
                            .cuisineType(response.getCuisineType())
                            .imageUrl(response.getImageUrl())
                            .minimumOrderAmount(response.getMinimumOrderAmount())
                            .openTime(response.getOpenTime())
                            .closeTime(response.getCloseTime())
                            .status(response.getStatus())
                            .rating(response.getRating())
                            .totalRatings(response.getTotalRatings())
                            .open(response.isOpen())
                            .distanceKm(Math.round(dist * 100.0) / 100.0)
                            .build();
                })
                .filter(r -> r.getDistanceKm() <= radiusKm)
                .sorted((a, b) -> Double.compare(a.getDistanceKm(), b.getDistanceKm()))
                .toList();
    }

    public RestaurantResponse getById(UUID id) {
        return mapper.toResponse(findActiveById(id));
    }

    @Transactional
    public RestaurantResponse create(String ownerEmail, CreateRestaurantRequest request) {
        User owner = userRepository.findByEmail(ownerEmail)
                .orElseThrow(() -> AppException.of(ErrorCode.USER_NOT_FOUND));

        Restaurant restaurant = Restaurant.builder()
                .owner(owner)
                .name(request.getName())
                .description(request.getDescription())
                .address(request.getAddress())
                .latitude(request.getLatitude())
                .longitude(request.getLongitude())
                .phone(request.getPhone())
                .imageUrl(request.getImageUrl())
                .cuisineType(request.getCuisineType())
                .minimumOrderAmount(request.getMinimumOrderAmount())
                .openTime(request.getOpenTime())
                .closeTime(request.getCloseTime())
                .build();

        return mapper.toResponse(restaurantRepository.save(restaurant));
    }

    @Transactional
    public RestaurantResponse approve(UUID id) {
        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> AppException.of(ErrorCode.RESTAURANT_NOT_FOUND));
        restaurant.setStatus(RestaurantStatus.ACTIVE);
        return mapper.toResponse(restaurantRepository.save(restaurant));
    }

    public Restaurant findActiveById(UUID id) {
        return restaurantRepository.findById(id)
                .orElseThrow(() -> AppException.of(ErrorCode.RESTAURANT_NOT_FOUND));
    }
}
