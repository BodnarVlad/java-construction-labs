package ua.camera.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import java.util.List;

public record CameraInfoDto(Long id, String name, @JsonProperty("device_type") String deviceType,
                            String status, List<String> features, Location location) {
    public record Location(String room, String floor) {}
}
