package com.example.coffeemenu.service;

import com.example.coffeemenu.exception.CoffeeNotFoundException;
import com.example.coffeemenu.model.Coffee;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CoffeeServiceTest {

    private CoffeeService service;

    @BeforeEach
    void setUp() {
        service = new CoffeeService();
    }

    @Test
    void startsWithTwoSeedCoffees() {
        List<Coffee> all = service.getAll();
        assertEquals(2, all.size());
        assertEquals("Espresso", all.get(0).getName());
        assertEquals("Latte", all.get(1).getName());
    }

    @Test
    void getByIdReturnsMatchingCoffee() {
        Coffee coffee = service.getById(1L);
        assertEquals("Espresso", coffee.getName());
        assertEquals(45.0, coffee.getPrice());
    }

    @Test
    void getByIdThrowsWhenMissing() {
        assertThrows(CoffeeNotFoundException.class, () -> service.getById(999L));
    }

    @Test
    void addGeneratesIdAndAppendsToList() {
        Coffee created = service.add(new Coffee(null, "Cappuccino", 60.0));

        assertNotNull(created.getId());
        assertEquals(3, service.getAll().size());
        assertEquals("Cappuccino", service.getById(created.getId()).getName());
    }

    @Test
    void updateChangesNameAndPrice() {
        Coffee updated = service.update(2L, new Coffee(null, "Latte", 50.0));

        assertEquals(50.0, updated.getPrice());
        assertEquals(50.0, service.getById(2L).getPrice());
    }

    @Test
    void updateThrowsWhenMissing() {
        assertThrows(CoffeeNotFoundException.class,
                () -> service.update(999L, new Coffee(null, "X", 1.0)));
    }

    @Test
    void deleteRemovesCoffeeFromList() {
        service.delete(1L);

        assertEquals(1, service.getAll().size());
        assertThrows(CoffeeNotFoundException.class, () -> service.getById(1L));
    }

    @Test
    void deleteThrowsWhenMissing() {
        assertThrows(CoffeeNotFoundException.class, () -> service.delete(999L));
    }

    @Test
    void searchByNameIsCaseInsensitiveAndPartial() {
        List<Coffee> results = service.searchByName("lat");

        assertEquals(1, results.size());
        assertEquals("Latte", results.get(0).getName());
    }

    @Test
    void searchByNameReturnsEmptyListWhenNoMatch() {
        assertTrue(service.searchByName("mocha").isEmpty());
    }
}
