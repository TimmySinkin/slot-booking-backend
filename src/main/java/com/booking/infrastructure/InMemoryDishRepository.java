package com.booking.infrastructure;

import com.booking.domain.Dish;
import com.booking.domain.repository.DishRepository;
import org.springframework.stereotype.Repository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Repository
public class InMemoryDishRepository implements DishRepository {

    private final Map<Long, Dish> dishes = new HashMap<>();

    @Override
    public Optional<Dish> findById(Long id) {
        return Optional.ofNullable(dishes.get(id));
    }

    public void save(Dish dish) {
        dishes.put(dish.getId(), dish);
    }
}
