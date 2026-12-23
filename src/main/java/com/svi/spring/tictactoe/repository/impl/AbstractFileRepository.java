package com.svi.spring.tictactoe.repository.impl;

import com.svi.spring.tictactoe.repository.RecordLock;
import com.svi.spring.tictactoe.validation.FieldRules;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/** File access shared by the repositories: one UTF-8 text file per id, one record per line. */
abstract class AbstractFileRepository {
    protected static final String DELIMITER = ",";
    protected static final String FILE_EXTENSION = ".txt";
    private static final Pattern ID_LINE = Pattern.compile(FieldRules.UUID_REGEX);

    private final Path folder;
    private final RecordLock recordLock;

    protected AbstractFileRepository(Path folder, RecordLock recordLock) {
        this.folder = folder;
        this.recordLock = recordLock;
    }

    protected List<String> readLines(String id) {
        return recordLock.withLocks(List.of(id), () -> {
            try {
                return Files.readAllLines(fileOf(id)).stream().filter(line -> !line.isBlank()).toList();
            } catch (NoSuchFileException e) {
                return List.of();
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
    }

    protected void appendLine(String id, String... fields) {
        recordLock.runWithLocks(List.of(id), () -> {
            try {
                Files.createDirectories(folder);
                Files.write(fileOf(id), List.of(String.join(DELIMITER, fields)),
                        StandardOpenOption.CREATE, StandardOpenOption.APPEND);
            } catch (IOException e) {
                throw new UncheckedIOException(e);
            }
        });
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

    /**
     * Game files and player files share one folder, so a file name alone does not say which kind a
     * file is. Its first line does: a player file holds only a gameid per line.
     */
    protected boolean isPlayerFile(List<String> lines) {
        return !lines.isEmpty() && ID_LINE.matcher(lines.getFirst()).matches();
    }

    private Path fileOf(String id) {
        return folder.resolve(id + FILE_EXTENSION);
    }
}
