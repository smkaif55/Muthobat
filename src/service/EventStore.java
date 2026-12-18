package service;

import java.io.*;
import java.nio.file.*;
import java.util.*;

public class EventStore {
    private final Path folder = Path.of(System.getProperty("user.home"), ".muthobhat");

    private Path file(Properties event) {
        return folder.resolve(UUID.fromString(event.getProperty("id")) + ".properties");
    }

    public void save(Properties event) throws IOException {
        Files.createDirectories(folder);
        Path temp = Files.createTempFile(folder, "event", ".tmp");
        try {
            try (OutputStream out = Files.newOutputStream(temp)) {
                event.store(out, "Muthobhat event");
            }
            Files.move(temp, file(event), StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    public List<Properties> load() throws IOException {
        List<Properties> events = new ArrayList<>();
        if (Files.isDirectory(folder)) {
            try (DirectoryStream<Path> files = Files.newDirectoryStream(folder, "*.properties")) {
                for (Path path : files) {
                    Properties event = new Properties();
                    try (InputStream in = Files.newInputStream(path)) {
                        event.load(in);
                    }
                    events.add(event);
                }
            }
        }
        events.sort(Comparator.comparing((Properties p) -> p.getProperty("date")).reversed());
        return events;
    }

    public void delete(Properties event) throws IOException {
        Files.delete(file(event));
    }
}
