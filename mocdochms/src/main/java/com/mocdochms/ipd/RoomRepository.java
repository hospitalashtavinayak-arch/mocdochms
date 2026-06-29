package com.mocdochms.ipd;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RoomRepository extends JpaRepository<Room, Long> {
	Optional<Room> findByIdAndBranchIdAndActiveTrueAndDeletedFalse(Long id, Long branchId);
}
