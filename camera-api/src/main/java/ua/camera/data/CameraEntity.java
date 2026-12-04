package ua.camera.data;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import ua.camera.dto.CameraInfoDto;

@Entity
@Table(name="cameras")
public class CameraEntity {
    @Id
    private Long id;
    private String name;
    private String deviceType;
    private String status;
    private String room;
    private String floor;

    protected CameraEntity() {}

    public CameraEntity(CameraInfoDto item) {
        id = item.id();
        name = item.name();
        deviceType = item.deviceType();
        status = item.status();
        if (item.location() != null) {
            room = item.location().room();
            floor = item.location().floor();
        }
    }

    public Long getId() { return id; }
    public String getName() { return name; }
    public String getDeviceType() { return deviceType; }
    public String getStatus() { return status; }
    public String getRoom() { return room; }
    public String getFloor() { return floor; }
}
