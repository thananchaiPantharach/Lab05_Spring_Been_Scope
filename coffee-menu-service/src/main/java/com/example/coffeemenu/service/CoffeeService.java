package com.example.coffeemenu.service;

import com.example.coffeemenu.exception.CoffeeNotFoundException;
import com.example.coffeemenu.model.Coffee;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Service layer.
 *
 * Owns all business logic and the actual data storage: a plain in-memory
 * {@link List} of {@link Coffee}. The Controller layer must never touch
 * this list directly - it only calls the methods exposed here.
 *
 * NOTE: data lives only in this List, in this JVM's heap memory. As soon
 * as the application stops (or restarts), everything here is gone. See
 * README.md / report Discussion §3 for how this could be made persistent
 * later (e.g. a database + JPA repository).
 */
@Service
public class CoffeeService {

    private final List<Coffee> coffees = new ArrayList<>();
    private final AtomicLong idGenerator = new AtomicLong(0);

    public CoffeeService() {
        // seed data so GET /coffees has something to show immediately
        add(new Coffee(null, "Espresso", 45.0));
        add(new Coffee(null, "Latte", 55.0));
    }

    /** Return every coffee currently in the menu. */
    public List<Coffee> getAll() {
        return coffees;
    }

    /** Find one coffee by id, or throw {@link CoffeeNotFoundException} if missing. */
    public Coffee getById(Long id) {
        return coffees.stream()
                .filter(c -> c.getId().equals(id))
                .findFirst()
                .orElseThrow(() -> new CoffeeNotFoundException(id));
    }

    /** Add a new coffee to the menu; the id is always generated here, not by the caller. */
    public Coffee add(Coffee coffee) {
        long newId = idGenerator.incrementAndGet();
        coffee.setId(newId);
        coffees.add(coffee);
        return coffee;
    }

    /** Replace the name/price of an existing coffee. Throws if the id is unknown. */
    public Coffee update(Long id, Coffee updated) {
        Coffee existing = getById(id);
        existing.setName(updated.getName());
        existing.setPrice(updated.getPrice());
        return existing;
    }

    /** Remove a coffee by id. Throws if the id is unknown. */
    public void delete(Long id) {
        Coffee existing = getById(id);
        coffees.remove(existing);
    }

    /**
     * Bonus feature: case-insensitive partial search by name, e.g.
     * GET /coffees/search?name=lat -> matches "Latte".
     */
    public List<Coffee> searchByName(String name) {
        String needle = name == null ? "" : name.trim().toLowerCase();
        return coffees.stream()
                .filter(c -> c.getName().toLowerCase().contains(needle))
                .toList();
    }
}
