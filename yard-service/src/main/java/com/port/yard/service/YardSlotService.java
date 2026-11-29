
package com.port.yard.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.port.yard.client.ContainerValidationClient;
import com.port.yard.entity.YardSlot;
import com.port.yard.exception.DuplicateResourceException;
import com.port.yard.exception.ResourceNotFoundException;
import com.port.yard.repository.YardSlotRepository;

@Service
public class YardSlotService {

    private final YardSlotRepository repository;
    private final ContainerValidationClient containerClient;

    public YardSlotService(
            YardSlotRepository repository,
            ContainerValidationClient containerClient) {
        this.repository = repository;
        this.containerClient = containerClient;
    }

    public List<YardSlot> getAll() {
        return repository.findAll();
    }

    public YardSlot getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Yard slot not found: " + id));
    }

    public YardSlot save(YardSlot slot) {

        if (repository.existsBySlotNumber(slot.getSlotNumber())) {
            throw new DuplicateResourceException("Slot number already exists");
        }

        slot.setStatus("AVAILABLE");
        slot.setAllocatedContainerId(null);

        return repository.save(slot);
    }

    public YardSlot update(Long id, YardSlot updatedSlot) {

        YardSlot existing = getById(id);

        if (repository.existsBySlotNumberAndIdNot(
                updatedSlot.getSlotNumber(), id)) {
            throw new DuplicateResourceException("Slot number already exists");
        }

        existing.setSlotNumber(updatedSlot.getSlotNumber());
        existing.setLocation(updatedSlot.getLocation());

        return repository.save(existing);
    }

    public void delete(Long id) {

        YardSlot slot = getById(id);

        if ("OCCUPIED".equalsIgnoreCase(slot.getStatus())) {
            throw new IllegalStateException(
                    "Cannot delete an occupied slot");
        }

        repository.delete(slot);
    }

    public YardSlot allocate(Long slotId, Long containerId) {

        YardSlot slot = getById(slotId);

        if (!"AVAILABLE".equalsIgnoreCase(slot.getStatus())) {
            throw new IllegalStateException(
                    "Yard slot is already occupied");
        }

        if (containerId == null || containerId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid container ID");
        }

        // Validate container through Container Service
        if (!containerClient.containerExists(containerId)) {
            throw new ResourceNotFoundException(
                    "Container not found: " + containerId);
        }

        if (repository.existsByAllocatedContainerId(containerId)) {
            throw new DuplicateResourceException(
                    "Container is already allocated to another yard slot");
        }

        slot.setAllocatedContainerId(containerId);
        slot.setStatus("OCCUPIED");

        return repository.save(slot);
    }

    public YardSlot release(Long slotId) {

        YardSlot slot = getById(slotId);

        if (!"OCCUPIED".equalsIgnoreCase(slot.getStatus())) {
            throw new IllegalStateException(
                    "Yard slot is already available");
        }

        slot.setAllocatedContainerId(null);
        slot.setStatus("AVAILABLE");

        return repository.save(slot);
    }
}
