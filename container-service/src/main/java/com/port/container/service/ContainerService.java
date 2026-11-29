
package com.port.container.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.port.container.entity.Container;
import com.port.container.repository.ContainerRepository;

@Service
@Transactional
public class ContainerService {

    private final ContainerRepository repository;

    public ContainerService(ContainerRepository repository) {
        this.repository = repository;
    }

    public List<Container> getAll() {
        return repository.findAll();
    }

    public Container getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() ->
                new RuntimeException("Container not found: " + id));
    }

    public Container save(Container container) {
        return repository.save(container);
    }

    public Container update(Long id, Container updated) {
        Container existing = getById(id);

        existing.setContainerNumber(updated.getContainerNumber());
        existing.setContainerType(updated.getContainerType());
        existing.setStatus(updated.getStatus());

        return repository.save(existing);
    }

    public void delete(Long id) {
        Container existing = getById(id);
        repository.delete(existing);
    }
}
