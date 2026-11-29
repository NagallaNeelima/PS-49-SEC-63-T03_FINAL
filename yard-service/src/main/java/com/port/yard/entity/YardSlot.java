
package com.port.yard.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "yard_slots")
public class YardSlot {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Slot number is required")
    @Column(unique = true, nullable = false)
    private String slotNumber;

    @NotBlank(message = "Location is required")
    private String location;

    private String status = "AVAILABLE";

    @Column(unique = true)
    private Long allocatedContainerId;

    public YardSlot() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getSlotNumber() {
        return slotNumber;
    }

    public void setSlotNumber(String slotNumber) {
        this.slotNumber = slotNumber;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Long getAllocatedContainerId() {
        return allocatedContainerId;
    }

    public void setAllocatedContainerId(Long allocatedContainerId) {
        this.allocatedContainerId = allocatedContainerId;
    }
}
