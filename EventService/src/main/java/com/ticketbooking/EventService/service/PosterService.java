package com.ticketbooking.EventService.service;

import com.ticketbooking.EventService.entity.EventPoster;
import com.ticketbooking.EventService.repository.PosterRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.stream.MemoryCacheImageInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.UUID;
import java.nio.file.Files;
import java.nio.file.Path;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PosterService {
    private final PosterRepository repository;

    private final Path directory;

    public PosterService(PosterRepository repository, @Value("${poster.directory:assets/posters}") String directory) {
        this.directory = Path.of(directory);
        this.repository = repository;
    }

    public EventPoster get(UUID id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    private Path path(EventPoster poster) {
        String extension = MediaType.IMAGE_PNG_VALUE.equals(poster.getContentType()) ? ".png" : ".jpg";
        return directory.resolve(poster.getId() + extension);
    }

    public FileSystemResource resource(EventPoster poster) {
        var resource = new FileSystemResource(path(poster));
        if (!resource.isReadable()) throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        return resource;
    }

    @Transactional
    public EventPoster upload(MultipartFile file) {
        String type = validate(file);
        EventPoster poster = repository.save(new EventPoster(type));
        try {
            Files.createDirectories(directory);
            try (var input = file.getInputStream()) {
                Files.copy(input, path(poster));
            }
            return poster;
        } catch (IOException ex) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Cannot store poster", ex);
        }
    }

    private String validate(MultipartFile file) {
        if (file.getSize() > 5 * 1024 * 1024) {
            throw new ResponseStatusException(HttpStatus.PAYLOAD_TOO_LARGE, "Poster exceeds 5 MB");
        }
        try {
            byte[] data = file.getBytes();
            try (var input = new MemoryCacheImageInputStream(new ByteArrayInputStream(data))) {
                var readers = ImageIO.getImageReaders(input);
                if (!readers.hasNext()) throw invalidImage();
                var reader = readers.next();
                try {
                    String type = switch (reader.getFormatName().toLowerCase(java.util.Locale.ROOT)) {
                        case "jpeg" -> MediaType.IMAGE_JPEG_VALUE;
                        case "png" -> MediaType.IMAGE_PNG_VALUE;
                        default -> throw invalidImage();
                    };
                    reader.setInput(input, true, true);
                    if ((long) reader.getWidth(0) * reader.getHeight(0) > 16_000_000) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Poster exceeds 16 megapixels");
                    }
                    reader.read(0);
                    return type;
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException | IllegalArgumentException ex) {
            throw invalidImage();
        }
    }

    private ResponseStatusException invalidImage() {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, "Upload a valid JPEG or PNG image");
    }
}

