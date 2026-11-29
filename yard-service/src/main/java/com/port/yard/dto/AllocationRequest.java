
package com.port.yard.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public class AllocationRequest {

    @NotNull(message = "Container ID is required")
    @Positive(message = "Container ID must be positive")
    private Long containerId;

    public Long getContainerId() {
        return containerId;
    }

    public void setContainerId(Long containerId) {
        this.containerId = containerId;
    }
}
