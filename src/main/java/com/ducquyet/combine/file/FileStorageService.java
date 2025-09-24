package com.ducquyet.combine.file;

import org.springframework.core.io.Resource;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Path;
import java.util.stream.Stream;

public interface FileStorageService {
    void init() throws IOException;
    void deleteAll() throws IOException;
    boolean delete(String filename) throws IOException;
    Path store(MultipartFile file);
    Path load(String filename);
    Resource loadAsResource(String filename) throws MalformedURLException;
    byte[] loadAsBytes(String filename) throws IOException;
    Stream<Path> loadAll() throws IOException;
}
