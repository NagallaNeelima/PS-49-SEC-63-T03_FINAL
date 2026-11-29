
package com.port.yard.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.port.yard.entity.YardSlot;

public interface YardSlotRepository
        extends JpaRepository<YardSlot, Long> {

    boolean existsBySlotNumber(String slotNumber);

    boolean existsBySlotNumberAndIdNot(
            String slotNumber, Long id);

    boolean existsByAllocatedContainerId(Long containerId);
}
