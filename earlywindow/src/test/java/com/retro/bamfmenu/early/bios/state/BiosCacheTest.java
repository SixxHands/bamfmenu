package com.retro.bamfmenu.early.bios.state;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BiosCacheTest {

    @TempDir
    Path gameDir;

    @Test
    void savedProgressReadsBack() {
        Properties properties = new Properties();
        properties.setProperty("tetrisHighScore", "4200");

        assertTrue(BiosCache.didSave(gameDir.toString(), properties));

        BiosCache.BiosCacheData data = assertInstanceOf(BiosCache.BiosCacheData.class, BiosCache.load(gameDir.toString()));
        assertEquals("4200", data.settings().get("tetrisHighScore"));
    }

    @Test
    void aMissingSaveFileReadsAsEmptyDefaults() {
        BiosCache.BiosCacheData data = assertInstanceOf(BiosCache.BiosCacheData.class, BiosCache.load(gameDir.toString()));

        assertTrue(data.settings().isEmpty());
    }

    @Test
    void aForeignSaveFileIsAFailureAndStaysOnDisk() throws IOException {
        Path file = BiosCache.cacheFile(gameDir.toString());
        Files.createDirectories(file.getParent());
        byte[] foreign = {1, 2, 3, 4, 5};
        Files.write(file, foreign);

        assertInstanceOf(BiosCache.BiosCacheFailure.class, BiosCache.load(gameDir.toString()));
        assertArrayEquals(foreign, Files.readAllBytes(file));
    }
}
