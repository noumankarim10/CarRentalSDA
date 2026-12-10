package com.driveeasy.crfms.service;

import com.driveeasy.crfms.exception.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.*;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;

/** Stores uploads on disk under uploads/<category>/<uuid>.<ext> (CNIC/licence scans, inspection and vehicle photos). */
@Service
public class FileStorageService {
    private static final Set<String> ALLOWED = Set.of(".jpg", ".jpeg", ".png", ".webp", ".gif", ".pdf");
    private final Path root;

    public FileStorageService(@Value("${app.upload-dir:uploads}") String dir) {
        this.root = Paths.get(dir).toAbsolutePath().normalize();
    }

    public String store(MultipartFile f, String category) {
        if (f == null || f.isEmpty()) throw new BadRequestException("The uploaded file is empty");
        String orig = StringUtils.cleanPath(Objects.requireNonNullElse(f.getOriginalFilename(), "file"));
        int dot = orig.lastIndexOf('.');
        String ext = dot >= 0 ? orig.substring(dot).toLowerCase() : "";
        if (!ALLOWED.contains(ext)) throw new BadRequestException("Only JPG, PNG, WEBP, GIF or PDF files are allowed");
        String name = UUID.randomUUID() + ext;
        try {
            Path dir = root.resolve(category);
            Files.createDirectories(dir);
            Files.copy(f.getInputStream(), dir.resolve(name), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("Could not store file", e);
        }
        return category + "/" + name;
    }

    public Resource load(String category, String name) {
        Path p = root.resolve(category).resolve(name).normalize();
        if (!p.startsWith(root) || !Files.isReadable(p)) throw new ResourceNotFoundException("File not found");
        return new FileSystemResource(p);
    }
}
