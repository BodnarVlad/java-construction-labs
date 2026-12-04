package ua.camera.service;

import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import ua.camera.client.CameraClient;
import ua.camera.data.CameraEntity;
import ua.camera.data.CameraRepository;
import ua.camera.dto.CameraInfoDto;
import ua.camera.dto.SnapshotDto;

@Service
public class CameraService {
    private static final Logger LOG = LoggerFactory.getLogger(CameraService.class);
    private final CameraClient client;
    private final CameraRepository repository;

    public CameraService(CameraClient client, CameraRepository repository) {
        this.client = client;
        this.repository = repository;
    }

    public CameraInfoDto info() {
        LOG.info("Requesting camera metadata");
        CameraInfoDto value = client.info();
        LOG.info("Camera metadata received");
        return value;
    }

    public SnapshotDto snapshot() {
        LOG.info("Requesting a snapshot");
        SnapshotDto value = client.snapshot();
        if (value == null || value.image() == null || value.image().isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Camera service returned no image");
        }
        LOG.info("Snapshot received");
        return value;
    }

    public List<CameraEntity> importCameras() {
        var reply = client.list();
        if (reply == null || reply.cameras() == null || reply.cameras().stream().anyMatch(x -> x == null || x.id() == null)) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Invalid camera list");
        }
        return repository.saveAll(reply.cameras().stream().map(CameraEntity::new).toList());
    }

    public List<CameraEntity> saved() { return repository.findAll(Sort.by("id")); }

    public CameraEntity saved(long id) {
        return repository.findById(id).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @Transactional
    public void delete(long id) { repository.delete(saved(id)); }
}
