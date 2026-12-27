package com.retro.bamfmenu.early.core.rhythm.registry;

import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OsuManiaImportTest {

    @TempDir
    Path dir;

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "0 | size=1kB done          | ",
            "1 | Unknown encoder 'vorbis' | vorbis exited 1: Unknown encoder 'vorbis'",
    })
    void transcodeReportsTheExitCodeAndLastLineOnlyWhenFfmpegFails(int exitCode, String lastLine, String expectedReason)
            throws IOException {
        Path ffmpeg = writeFakeFfmpeg(lastLine, exitCode);
        Path mp3 = Files.writeString(dir.resolve("song.mp3"), "not audio");

        Optional<OsuManiaImport.TranscodeFailure> failure = OsuManiaImport.transcode(ffmpeg.toString(), mp3, dir.resolve("song.ogg"));

        assertEquals(Optional.ofNullable(expectedReason).map(OsuManiaImport.TranscodeFailure::new), failure);
    }

    private Path writeFakeFfmpeg(String lastLine, int exitCode) throws IOException {
        if (System.getProperty("os.name").toLowerCase().contains("win")) {
            return Files.writeString(dir.resolve("ffmpeg.cmd"), "@echo off\r\n"
                    + "for %%a in (%*) do set last=%%~a\r\n"
                    + "if " + exitCode + "==0 echo ogg> \"%last%\"\r\n"
                    + "echo " + lastLine + "\r\n"
                    + "exit /b " + exitCode + "\r\n");
        }
        Path script = Files.writeString(dir.resolve("ffmpeg"), "#!/bin/sh\n"
                + "for last; do :; done\n"
                + "if [ " + exitCode + " -eq 0 ]; then echo ogg > \"$last\"; fi\n"
                + "echo \"" + lastLine + "\"\n"
                + "exit " + exitCode + "\n");
        if (!script.toFile().setExecutable(true)) {
            throw new IOException("could not mark " + script + " executable");
        }
        return script;
    }
}
