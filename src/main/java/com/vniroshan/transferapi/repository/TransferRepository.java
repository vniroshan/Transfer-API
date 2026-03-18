package com.vniroshan.transferapi.repository;

import com.vniroshan.transferapi.entity.Transfer;
import com.vniroshan.transferapi.entity.Transfer.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TransferRepository extends JpaRepository<Transfer, String> {
    List<Transfer> findByUserId(String userId);
    List<Transfer> findByUserIdAndStatus(String userId, TransferStatus status);
    List<Transfer> findByUserIdOrderByCreatedAtDesc(String userId);
}
