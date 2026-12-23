package com.booking.domain.repository;

import com.booking.domain.Dish;

import java.util.Optional;

public interface DishRepository {
    Optional<Dish> findById(Long id);
}
