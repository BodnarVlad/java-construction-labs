package ua.camera.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import ua.camera.dto.CameraInfoDto;
import ua.camera.dto.CameraListDto;
import ua.camera.dto.SnapshotDto;

@FeignClient(name = "camera", url = "${camera.base-url}")
public interface CameraClient {
    @GetMapping("${camera.info-path}")
    CameraInfoDto info();

    @PutMapping("${camera.snapshot-path}")
    SnapshotDto snapshot();

    @GetMapping("${camera.list-path}")
    CameraListDto list();
}
