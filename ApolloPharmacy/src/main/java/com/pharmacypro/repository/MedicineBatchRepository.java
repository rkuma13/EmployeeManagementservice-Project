package com.pharmacypro.repository;

import com.pharmacypro.entity.MedicineBatch;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface MedicineBatchRepository extends JpaRepository<MedicineBatch, Long> {
    Optional<MedicineBatch> findByMedicineIdAndBatchNumber(Long medicineId, String batchNumber);

    @Query("select b from MedicineBatch b where b.medicine.id=:medicineId and b.quantity>0 and b.expiryDate>:today order by b.expiryDate asc, b.id asc")
    List<MedicineBatch> findAvailableFefo(@Param("medicineId") Long medicineId, @Param("today") LocalDate today);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from MedicineBatch b where b.id=:id")
    Optional<MedicineBatch> findByIdForUpdate(@Param("id") Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from MedicineBatch b where b.medicine.id=:medicineId and b.quantity>0 and b.expiryDate>:today order by b.expiryDate asc, b.id asc")
    List<MedicineBatch> findAvailableFefoForUpdate(@Param("medicineId") Long medicineId, @Param("today") LocalDate today);
}