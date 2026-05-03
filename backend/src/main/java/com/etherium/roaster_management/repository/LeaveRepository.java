package com.etherium.roaster_management.repository;

import com.etherium.roaster_management.entity.EmployeeLeave;
import com.etherium.roaster_management.enums.LeaveStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.time.LocalDateTime;

public interface LeaveRepository extends JpaRepository<EmployeeLeave, Long> {

    @Query("SELECT l FROM EmployeeLeave l WHERE (:status IS NULL OR l.leaveStatus = :status) " +
            "AND (:startDate IS NULL OR l.startDate >= :startDate) " +
            "AND (:endDate IS NULL OR l.endDate <= :endDate)")
    Page<EmployeeLeave> findByLeaveStatusAndDateRange(@Param("status") LeaveStatus status,
                                                      @Param("startDate") LocalDateTime startDate,
                                                      @Param("endDate") LocalDateTime endDate,
                                                      Pageable pageable);

    int countByLeaveStatus(LeaveStatus leaveStatus);


}
