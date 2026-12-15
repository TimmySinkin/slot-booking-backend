package com.booking.domain.repository;

import com.booking.domain.Kitchen;

import java.util.Optional;

public interface KitchenRepository {
    Kitchen save(Kitchen kitchen);
    Optional<Kitchen> findById(Long id);
}
