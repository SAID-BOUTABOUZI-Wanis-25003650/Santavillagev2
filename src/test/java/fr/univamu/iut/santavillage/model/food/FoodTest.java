package fr.univamu.iut.santavillage.model.food;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class FoodTest {

    @ParameterizedTest
    @EnumSource(Food.class)
    void everyFoodIsNourishing(Food food) {
        assertTrue(food.getNutritionalValue() > 0);
        assertFalse(food.getLabel().isBlank());
    }

    @Test
    void onlyCandiesAreTreats() {
        assertTrue(Food.CANDY.isTreat());
        assertTrue(Food.CANDY_CANE.isTreat());
        assertFalse(Food.OATMEAL.isTreat());
    }
}
