package com.svi.spring.tictactoe.repository.impl;

import com.svi.spring.tictactoe.validation.FieldRules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.stream.Stream;

/** File access shared by the repositories: one text file per id, one record per line. */
abstract class AbstractFileRepository {

    protected static final String DELIMITER = ",";
    private static final String FILE_EXTENSION = ".txt";

    private final Path folder;

    protected AbstractFileRepository(Path folder) {
        this.folder = folder;
    }

    protected List<String> readLines(String id) {
        Path file = fileOf(id);
        if (Files.notExists(file)) {
            return List.of();
        }
        try {
            return Files.readAllLines(file).stream().filter(line -> !line.isBlank()).toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    protected void appendLine(String id, String... fields) {
        try {
            Files.createDirectories(folder);
            Files.write(fileOf(id), List.of(String.join(DELIMITER, fields)),
                    StandardOpenOption.CREATE, StandardOpenOption.APPEND);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    protected List<String> findIds() {
        if (Files.notExists(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.map(file -> file.getFileName().toString())
                    .filter(name -> name.endsWith(FILE_EXTENSION))
                    .map(name -> name.substring(0, name.length() - FILE_EXTENSION.length()))
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    /** Game and player files share one folder. A player file holds only a gameid per line. */
    protected boolean isPlayerFile(List<String> lines) {
        return !lines.isEmpty() && lines.getFirst().matches(FieldRules.UUID_REGEX);
    }

    private Path fileOf(String id) {
        return folder.resolve(id + FILE_EXTENSION);
    }
}
