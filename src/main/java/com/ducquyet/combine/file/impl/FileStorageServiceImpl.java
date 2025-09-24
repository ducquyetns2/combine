package com.ducquyet.combine.file.impl;

import com.ducquyet.combine.exception.StorageException;
import com.ducquyet.combine.file.FileStorageService;
import com.ducquyet.combine.file.StorageProperties;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.FileSystemUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.UUID;
import java.util.stream.Stream;

@Service
@Slf4j
public class FileStorageServiceImpl implements FileStorageService {
    private final Path rootLocation;

    public FileStorageServiceImpl(StorageProperties properties) {
        if (properties.getRootLocation() == null || properties.getRootLocation().trim().isEmpty()) {
            throw new StorageException("File storage location can not be empty");
        }
        rootLocation = Paths.get(properties.getRootLocation());
    }

    @Override
    public void init() throws IOException {
        if (!Files.exists(rootLocation)) {
            Files.createDirectories(rootLocation);
        }
    }

    @Override
    public void deleteAll() throws IOException {
        if (Files.exists(rootLocation)) {
            FileSystemUtils.deleteRecursively(rootLocation);
        }
    }

    @Override
    public boolean delete(String filename) throws IOException {
        Path filePath = load(filename);
        return filePath.toFile().delete();
    }

    @Override
    public Path store(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new StorageException("File cannot empty");
        String newFilename = changeFilename(file.getOriginalFilename());
        Path targetPath = rootLocation.resolve(newFilename).normalize().toAbsolutePath();
        try {
            Files.copy(file.getInputStream(), targetPath, StandardCopyOption.REPLACE_EXISTING);
            return targetPath;
        } catch (IOException ioException) {
            log.error(ioException.getMessage());
            throw new StorageException("fail to store file: " + file.getOriginalFilename());
        }
    }

    @Override
    public Path load(String filename) {
        return rootLocation.resolve(filename);
    }

    @Override
    public Resource loadAsResource(String filename) throws MalformedURLException {
        UrlResource resource = new UrlResource(load(filename).toUri());
        if (resource.exists() && resource.isReadable()) {
            return resource;
        } else {
            throw new StorageException("Cannot read file: " + filename);
        }
    }

    @Override
    public byte[] loadAsBytes(String filename) throws IOException {
        return Files.readAllBytes(rootLocation.resolve(filename));
    }

    @Override
    public Stream<Path> loadAll() throws IOException {
        try (Stream<Path> pathStream = Files.walk(rootLocation, 1)) {
            return pathStream.filter(path -> path.equals(this.rootLocation))
                    .map(rootLocation::relativize);
        }
    }

    private String getFileExtension(String filename) {
        if (!filenameNotEmpty(filename)) {
            return "";
        }
        int lastDotIndex = filename.lastIndexOf(".");
        if (lastDotIndex == -1) {
            return "";
        }
        return filename.substring(lastDotIndex + 1).trim().toLowerCase();
    }

    private String changeFilename(String filename) {
        if (!filenameNotEmpty(filename)) return "";
        String fileExtension = getFileExtension(filename);
        return UUID.randomUUID() + "." + fileExtension;
    }

    private boolean isFileValid(String filename) {
        return filenameNotEmpty(filename) && Files.exists(rootLocation.resolve(filename));
    }

    private boolean filenameNotEmpty(String filename) {
        return filename != null && !filename.trim().isEmpty();
    }
}
