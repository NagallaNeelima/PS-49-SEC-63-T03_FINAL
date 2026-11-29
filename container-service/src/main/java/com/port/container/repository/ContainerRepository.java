
package com.port.container.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.port.container.entity.Container;

public interface ContainerRepository
        extends JpaRepository<Container, Long> {
}
