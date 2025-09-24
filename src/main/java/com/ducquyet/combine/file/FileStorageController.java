package com.ducquyet.combine.file;

import com.ducquyet.combine.file.impl.FileStorageServiceImpl;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.IOException;

@RestController
@RequestMapping("/public/files")
@RequiredArgsConstructor
public class FileStorageController {
    private final FileStorageServiceImpl fileStorageService;

    @GetMapping("/bytes/{filename}")
    ResponseEntity<byte[]> readFileAsBytes(@PathVariable String filename) throws IOException {
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(fileStorageService.loadAsBytes(filename));
    }

    @GetMapping("/resource/{filename}")
    ResponseEntity<Resource> readFileAsResource(@PathVariable String filename) throws IOException {
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + filename + "\"")
                .body(fileStorageService.loadAsResource(filename));
    }
}
