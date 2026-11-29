
package com.port.yard.service;

import java.util.List;
import java.util.Optional;

import com.port.yard.client.ContainerValidationClient;
import com.port.yard.entity.YardSlot;
import com.port.yard.exception.DuplicateResourceException;
import com.port.yard.exception.ResourceNotFoundException;
import com.port.yard.repository.YardSlotRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class YardSlotServiceTest {

    @Mock
    private YardSlotRepository repository;

    @Mock
    private ContainerValidationClient containerClient;

    @InjectMocks
    private YardSlotService service;

    private YardSlot createSlot() {
        YardSlot slot = new YardSlot();
        slot.setId(1L);
        slot.setSlotNumber("A01");
        slot.setLocation("North Yard");
        slot.setStatus("AVAILABLE");
        return slot;
    }

    @Test
    void testGetAll() {
        when(repository.findAll()).thenReturn(List.of(createSlot()));

        assertThat(service.getAll()).hasSize(1);
    }

    @Test
    void testGetById() {
        when(repository.findById(1L)).thenReturn(Optional.of(createSlot()));

        assertThat(service.getById(1L).getSlotNumber()).isEqualTo("A01");
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void testSave() {
        YardSlot slot = createSlot();
        when(repository.existsBySlotNumber("A01")).thenReturn(false);
        when(repository.save(slot)).thenReturn(slot);

        YardSlot result = service.save(slot);

        assertThat(result.getStatus()).isEqualTo("AVAILABLE");
        verify(repository).save(slot);
    }

    @Test
    void testSaveDuplicate() {
        YardSlot slot = createSlot();
        when(repository.existsBySlotNumber("A01")).thenReturn(true);

        assertThatThrownBy(() -> service.save(slot))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void testUpdate() {
        YardSlot existing = createSlot();
        YardSlot updated = createSlot();
        updated.setSlotNumber("A02");
        updated.setLocation("South Yard");

        when(repository.findById(1L)).thenReturn(Optional.of(existing));
        when(repository.existsBySlotNumberAndIdNot("A02", 1L))
                .thenReturn(false);
        when(repository.save(existing)).thenReturn(existing);

        YardSlot result = service.update(1L, updated);

        assertThat(result.getSlotNumber()).isEqualTo("A02");
        assertThat(result.getLocation()).isEqualTo("South Yard");
    }

    @Test
    void testDelete() {
        YardSlot slot = createSlot();
        when(repository.findById(1L)).thenReturn(Optional.of(slot));

        service.delete(1L);

        verify(repository).delete(slot);
    }

    @Test
    void testDeleteOccupied() {
        YardSlot slot = createSlot();
        slot.setStatus("OCCUPIED");
        when(repository.findById(1L)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> service.delete(1L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void testAllocate() {
        YardSlot slot = createSlot();

        when(repository.findById(1L)).thenReturn(Optional.of(slot));
        when(containerClient.containerExists(100L)).thenReturn(true);
        when(repository.existsByAllocatedContainerId(100L)).thenReturn(false);
        when(repository.save(slot)).thenReturn(slot);

        YardSlot result = service.allocate(1L, 100L);

        assertThat(result.getStatus()).isEqualTo("OCCUPIED");
        assertThat(result.getAllocatedContainerId()).isEqualTo(100L);
    }

    @Test
    void testAllocateOccupiedSlot() {
        YardSlot slot = createSlot();
        slot.setStatus("OCCUPIED");

        when(repository.findById(1L)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> service.allocate(1L, 100L))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void testAllocateAlreadyAllocatedContainer() {
        YardSlot slot = createSlot();

        when(repository.findById(1L)).thenReturn(Optional.of(slot));
        when(containerClient.containerExists(100L)).thenReturn(true);
        when(repository.existsByAllocatedContainerId(100L)).thenReturn(true);

        assertThatThrownBy(() -> service.allocate(1L, 100L))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void testAllocateNonExistingContainer() {
        YardSlot slot = createSlot();

        when(repository.findById(1L)).thenReturn(Optional.of(slot));
        when(containerClient.containerExists(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.allocate(1L, 999L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void testRelease() {
        YardSlot slot = createSlot();
        slot.setStatus("OCCUPIED");
        slot.setAllocatedContainerId(100L);

        when(repository.findById(1L)).thenReturn(Optional.of(slot));
        when(repository.save(slot)).thenReturn(slot);

        YardSlot result = service.release(1L);

        assertThat(result.getStatus()).isEqualTo("AVAILABLE");
        assertThat(result.getAllocatedContainerId()).isNull();
    }

    @Test
    void testReleaseAvailableSlot() {
        YardSlot slot = createSlot();

        when(repository.findById(1L)).thenReturn(Optional.of(slot));

        assertThatThrownBy(() -> service.release(1L))
                .isInstanceOf(IllegalStateException.class);
    }
}
