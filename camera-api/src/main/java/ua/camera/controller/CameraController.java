package ua.camera.controller;

import feign.FeignException;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Base64;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import ua.camera.data.CameraEntity;
import ua.camera.dto.CameraInfoDto;
import ua.camera.service.CameraService;

@RestController
@RequestMapping("/api/v1/camera")
@Tag(name = "Camera")
public class CameraController {
    private final CameraService service;
    private final boolean jsonSnapshot;

    public CameraController(CameraService service, @Value("${camera.snapshot-json:false}") boolean jsonSnapshot) {
        this.service = service;
        this.jsonSnapshot = jsonSnapshot;
    }

    @GetMapping("/info")
    public CameraInfoDto info() { return service.info(); }

    @PostMapping(value = "/snapshot", produces = {MediaType.IMAGE_JPEG_VALUE, MediaType.APPLICATION_JSON_VALUE})
    public ResponseEntity<?> snapshot() {
        var snapshot = service.snapshot();
        if (jsonSnapshot) return ResponseEntity.ok().contentType(MediaType.APPLICATION_JSON).body(snapshot);
        byte[] image;
        try {
            image = Base64.getDecoder().decode(snapshot.image());
        } catch (IllegalArgumentException error) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid snapshot encoding", error);
        }
        if (image.length < 3 || image[0] != (byte) 0xff || image[1] != (byte) 0xd8 || image[2] != (byte) 0xff) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Snapshot is not JPEG");
        }
        return ResponseEntity.ok().contentType(MediaType.IMAGE_JPEG).body(image);
    }

    @PostMapping("/import")
    public List<CameraEntity> importCameras() { return service.importCameras(); }

    @GetMapping("/saved")
    public List<CameraEntity> saved() { return service.saved(); }

    @GetMapping("/saved/{id}")
    public CameraEntity saved(@PathVariable long id) { return service.saved(id); }

    @DeleteMapping("/saved/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable long id) { service.delete(id); }

    @ExceptionHandler(FeignException.class)
    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    public void upstreamError() {}
}
