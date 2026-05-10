package com.delivery.api.domain.menu.service;

import com.delivery.api.domain.menu.dto.request.CreateMenuItemRequest;
import com.delivery.api.domain.menu.dto.response.MenuItemResponse;
import com.delivery.api.domain.menu.entity.MenuItem;
import com.delivery.api.domain.menu.mapper.MenuMapper;
import com.delivery.api.domain.menu.repository.MenuItemRepository;
import com.delivery.api.domain.restaurant.entity.Restaurant;
import com.delivery.api.domain.restaurant.repository.RestaurantRepository;
import com.delivery.api.shared.exception.AppException;
import com.delivery.api.shared.exception.ErrorCode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class MenuService {

    private final MenuItemRepository menuItemRepository;
    private final RestaurantRepository restaurantRepository;
    private final MenuMapper menuMapper;

    public List<MenuItemResponse> getMenuByRestaurant(UUID restaurantId) {
        return menuItemRepository.findByRestaurantIdAndAvailableTrue(restaurantId)
                .stream().map(menuMapper::toResponse).toList();
    }

    public MenuItemResponse getById(UUID id) {
        return menuMapper.toResponse(findEntityById(id));
    }

    @Transactional
    public MenuItemResponse create(UUID restaurantId, String ownerEmail, CreateMenuItemRequest request) {
        Restaurant restaurant = restaurantRepository.findByIdAndOwnerId(restaurantId,
                restaurantRepository.findById(restaurantId)
                        .orElseThrow(() -> AppException.of(ErrorCode.RESTAURANT_NOT_FOUND)).getOwner().getId())
                .orElseThrow(() -> AppException.of(ErrorCode.RESTAURANT_NOT_OWNED));

        MenuItem item = MenuItem.builder()
                .restaurant(restaurant)
                .name(request.getName())
                .description(request.getDescription())
                .price(request.getPrice())
                .imageUrl(request.getImageUrl())
                .category(request.getCategory())
                .prepTimeMinutes(request.getPrepTimeMinutes())
                .build();

        return menuMapper.toResponse(menuItemRepository.save(item));
    }

    @Transactional
    public void toggleAvailability(UUID id) {
        MenuItem item = findEntityById(id);
        item.setAvailable(!item.isAvailable());
        menuItemRepository.save(item);
    }

    @Transactional
    public void delete(UUID id) {
        menuItemRepository.delete(findEntityById(id));
    }

    public MenuItem findEntityById(UUID id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> AppException.of(ErrorCode.MENU_ITEM_NOT_FOUND));
    }
}
