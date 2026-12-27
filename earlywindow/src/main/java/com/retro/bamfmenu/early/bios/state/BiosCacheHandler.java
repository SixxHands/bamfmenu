package com.retro.bamfmenu.early.bios.state;

import java.util.Properties;

public final class BiosCacheHandler {

    private final String gameDir;
    private boolean unreadable;

    public BiosCacheHandler(String gameDir) {
        this.gameDir = gameDir;
    }

    public BiosCache.BiosCacheLoadResult load() {
        BiosCache.BiosCacheLoadResult loadResult = BiosCache.load(gameDir);
        unreadable = loadResult instanceof BiosCache.BiosCacheFailure;
        return loadResult;
    }

    public boolean didSave(Properties properties) {
        return !unreadable && BiosCache.didSave(gameDir, properties);
    }

    public void reset() {
        BiosCache.delete(gameDir);
        unreadable = false;
    }
}
