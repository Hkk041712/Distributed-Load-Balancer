
package com.distributed.loadbalancer.servers.rest;

import com.distributed.loadbalancer.services.FileService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.Map;
import java.util.concurrent.Semaphore;

@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    private final Semaphore semaphore = new Semaphore(5);

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    @PostMapping("/analyze")
    public ResponseEntity<?> analyzeFile(
            @RequestParam("file") MultipartFile file) {

        if (!semaphore.tryAcquire()) {
            return ResponseEntity
                    .status(HttpStatus.SERVICE_UNAVAILABLE)
                    .body(Map.of(
                            "status", "SERVER_FULL",
                            "message", "Maximum capacity of 5 requests reached."
                    ));
        }

        try {
            Map<String, Object> result =
                    fileService.analyzeFile(file);

            result.put("status", "SUCCESS");

            return ResponseEntity.ok(result);

        } catch (IllegalArgumentException e) {

            return ResponseEntity
                    .badRequest()
                    .body(Map.of(
                            "status", "ERROR",
                            "message", e.getMessage()
                    ));

        } catch (IOException e) {

            return ResponseEntity
                    .status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of(
                            "status", "ERROR",
                            "message", "Could not read the uploaded file."
                    ));

        } finally {
            semaphore.release();
        }
    }
}
