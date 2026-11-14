package com.tennistracker.storage;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.tennistracker.model.Match;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MatchRepository {

private static final Path DEFAULT_STORAGE_PATH = Paths.get("data", "matches.json");

private final Path storagePath;
private final ObjectMapper objectMapper;

public MatchRepository() {
    this(DEFAULT_STORAGE_PATH);
}

public MatchRepository(Path storagePath) {
    this.storagePath = storagePath;
    this.objectMapper = createObjectMapper();
}

private static ObjectMapper createObjectMapper() {
    ObjectMapper mapper = new ObjectMapper();
    // Register JavaTimeModule so Jackson serializes LocalDate cleanly.
    mapper.registerModule(new JavaTimeModule());
    // Write ISO-8601 date strings ("2026-11-12") instead of numeric arrays.
    mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    // Format JSON with indentation so saved match files stay human-readable.
    mapper.enable(SerializationFeature.INDENT_OUTPUT);
    return mapper;
}

public List<Match> findAll() throws IOException {
    if (Files.notExists(storagePath) || Files.size(storagePath) == 0) {
        return new ArrayList<>();
    }
    List<Match> matches = objectMapper.readValue(
            storagePath.toFile(),
            new TypeReference<List<Match>>() {}
    );
    return matches != null ? new ArrayList<>(matches) : new ArrayList<>();
}

public void save(Match match) throws IOException {
    List<Match> matches = findAll();
    matches.add(match);
    saveAll(matches);
}

public void saveAll(List<Match> matches) throws IOException {
    Path parent = storagePath.getParent();
    if (parent != null) {
        Files.createDirectories(parent);
    }
    objectMapper.writeValue(storagePath.toFile(), matches);
}

public List<Match> findAllReadOnly() throws IOException {
    return Collections.unmodifiableList(findAll());
}

public Path getStoragePath() {
    return storagePath;
}
}