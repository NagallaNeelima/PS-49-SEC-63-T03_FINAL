
package com.port.container.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import com.port.container.entity.Container;
import com.port.container.repository.ContainerRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ContainerServiceTest {

    @Mock
    private ContainerRepository repository;

    @InjectMocks
    private ContainerService service;

    private Container container;

    @BeforeEach
    void setUp() {
        container = new Container();
        container.setId(1L);
        container.setContainerNumber("CONT1001");
        container.setContainerType("20FT");
        container.setStatus("AVAILABLE");
    }

    @Test
    void testGetAll() {
        when(repository.findAll()).thenReturn(List.of(container));

        List<Container> result = service.getAll();

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getContainerNumber())
                .isEqualTo("CONT1001");
    }

    @Test
    void testGetById() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(container));

        Container result = service.getById(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getContainerNumber())
                .isEqualTo("CONT1001");
    }

    @Test
    void testGetByIdNotFound() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.getById(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Container not found: 99");
    }

    @Test
    void testSave() {
        when(repository.save(container)).thenReturn(container);

        Container result = service.save(container);

        assertThat(result).isNotNull();
        assertThat(result.getContainerNumber())
                .isEqualTo("CONT1001");
        verify(repository).save(container);
    }

    @Test
    void testUpdate() {
        Container updated = new Container();
        updated.setContainerNumber("CONT2001");
        updated.setContainerType("40FT");
        updated.setStatus("OCCUPIED");

        when(repository.findById(1L))
                .thenReturn(Optional.of(container));
        when(repository.save(container)).thenReturn(container);

        Container result = service.update(1L, updated);

        assertThat(result.getContainerNumber())
                .isEqualTo("CONT2001");
        assertThat(result.getContainerType())
                .isEqualTo("40FT");
        assertThat(result.getStatus())
                .isEqualTo("OCCUPIED");

        verify(repository).save(container);
    }

    @Test
    void testDelete() {
        when(repository.findById(1L))
                .thenReturn(Optional.of(container));

        service.delete(1L);

        verify(repository).delete(container);
    }

    @Test
    void testDeleteNotFound() {
        when(repository.findById(99L))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.delete(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("Container not found: 99");

        verify(repository, never()).delete(any());
    }
}
