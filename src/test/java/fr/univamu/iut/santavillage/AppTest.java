package fr.univamu.iut.santavillage;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

/**
 * Test de fumée vérifiant la chaîne de build.
 */
class AppTest {

    @Test
    void applicationNameIsDefined() {
        assertEquals("Village du Père Noël", App.APPLICATION_NAME);
    }
}
