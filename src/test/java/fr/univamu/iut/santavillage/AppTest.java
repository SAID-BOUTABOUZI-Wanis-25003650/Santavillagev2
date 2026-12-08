package fr.univamu.iut.santavillage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import fr.univamu.iut.santavillage.simulation.Difficulty;

class AppTest {

    @Test
    void applicationNameIsDefined() {
        assertEquals("Village du Père Noël", App.APPLICATION_NAME);
    }

    @Test
    void optionsAreParsed() {
        App.Options options = App.Options.parse(new String[] {"--difficulty=hard", "--seed=12"});
        assertEquals(Optional.of(Difficulty.HARD), options.difficulty());
        assertEquals(12, options.seed());
        assertTrue(App.Options.parse(new String[0]).difficulty().isEmpty());
        assertTrue(App.Options.parse(new String[] {"--gui"}).gui());
        assertThrows(IllegalArgumentException.class, () -> App.Options.parse(new String[] {"--difficulty=x"}));
        assertThrows(IllegalArgumentException.class, () -> App.Options.parse(new String[] {"--oops"}));
    }

    @Test
    void mainRunsAGameFromStandardInput() {
        InputStream originalIn = System.in;
        PrintStream originalOut = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        try {
            System.setIn(new ByteArrayInputStream("1\n9\n0\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(buffer, true, StandardCharsets.UTF_8));
            App.main(new String[] {"--seed=3"});
            App.main(new String[] {"--bad"});
        } finally {
            System.setIn(originalIn);
            System.setOut(originalOut);
        }
        String output = buffer.toString(StandardCharsets.UTF_8);
        assertTrue(output.contains("Choisissez la difficulté"));
        assertTrue(output.contains("Unité de temps n°1"));
        assertTrue(output.contains("Usage"));
    }
}
