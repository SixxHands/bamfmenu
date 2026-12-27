package com.retro.bamfmenu.early.bios.state;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BiosCacheHandlerTest {

    @TempDir
    Path gameDir;

    @Test
    void anUnreadableSaveIsNeverOverwrittenWithDefaultsUntilResetCache() throws IOException {
        Path file = BiosCache.cacheFile(gameDir.toString());
        Files.createDirectories(file.getParent());
        byte[] unreadableBytes = {1, 2, 3, 4, 5};
        Files.write(file, unreadableBytes);
        BiosCacheHandler handler = new BiosCacheHandler(gameDir.toString());
        handler.load();

        boolean savedOverIt = handler.didSave(new Properties());

        assertFalse(savedOverIt);
        assertArrayEquals(unreadableBytes, Files.readAllBytes(file));

        handler.reset();

        assertTrue(handler.didSave(new Properties()));
    }
}
