package com.booking.infrastructure;

import com.booking.domain.Kitchen;
import com.booking.domain.repository.KitchenRepository;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public class InMemoryKitchenRepository implements KitchenRepository {
    private final Map<Long, Kitchen> kitchens = new HashMap<Long, Kitchen>();

    @Override
    public Kitchen save(Kitchen kitchen) {
        kitchens.put(kitchen.getId(), kitchen);
        return kitchen;
    }

    @Override
    public Optional<Kitchen> findById(Long id) {
        return Optional.ofNullable(kitchens.get(id));
    }
}
