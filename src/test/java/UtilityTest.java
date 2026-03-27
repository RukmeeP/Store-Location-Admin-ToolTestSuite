import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UtilityTest {
    private final Path sequenceFile = Path.of("target", "store-number-sequence.txt");
    private String originalSequenceFileContents;
    private boolean sequenceFileOriginallyExisted;

    @AfterEach
    void restoreSequenceFile() throws IOException {
        if (sequenceFileOriginallyExisted) {
            Files.createDirectories(sequenceFile.getParent());
            Files.writeString(sequenceFile, originalSequenceFileContents);
        } else {
            Files.deleteIfExists(sequenceFile);
        }
    }

    @Test
    void getRandomFourDigitNumberReturnsIncrementalNonRepeatingValues() throws IOException {
        backupSequenceFile();
        Files.createDirectories(sequenceFile.getParent());
        Files.writeString(sequenceFile, "9800");

        int first = Utility.getRandomFourDigitNumber();
        int second = Utility.getRandomFourDigitNumber();
        int third = Utility.getRandomFourDigitNumber();

        assertEquals(9801, first);
        assertEquals(9802, second);
        assertEquals(9803, third);
        assertNotEquals(first, second);
        assertNotEquals(second, third);
        assertEquals("9803", Files.readString(sequenceFile).trim());
    }

    @Test
    void getRandomFourDigitNumberStopsAfter9999InsteadOfRepeating() throws IOException {
        backupSequenceFile();
        Files.createDirectories(sequenceFile.getParent());
        Files.writeString(sequenceFile, "9998");

        int lastAvailable = Utility.getRandomFourDigitNumber();
        IllegalStateException exception = assertThrows(
                IllegalStateException.class,
                Utility::getRandomFourDigitNumber
        );

        assertEquals(9999, lastAvailable);
        assertTrue(exception.getMessage().contains("No unused 4-digit store numbers remain"));
        assertEquals("9999", Files.readString(sequenceFile).trim());
    }

    private void backupSequenceFile() throws IOException {
        sequenceFileOriginallyExisted = Files.exists(sequenceFile);
        originalSequenceFileContents = sequenceFileOriginallyExisted
                ? Files.readString(sequenceFile)
                : "";
    }
}

