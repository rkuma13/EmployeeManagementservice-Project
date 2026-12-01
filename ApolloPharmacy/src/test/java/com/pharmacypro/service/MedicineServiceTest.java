package com.pharmacypro.service;

import com.pharmacypro.dto.MedicineRequest;
import com.pharmacypro.entity.Medicine;
import com.pharmacypro.repository.MedicineRepository;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.*;
import org.mockito.junit.jupiter.MockitoExtension;
import java.math.BigDecimal;
import java.time.LocalDate;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class MedicineServiceTest {
    @Mock MedicineRepository repository;
    @InjectMocks MedicineService service;

    @Test void createsMedicine() {
        MedicineRequest request = new MedicineRequest("Paracetamol","BAR-100","Tablet","B10",
            LocalDate.now().plusYears(1),new BigDecimal("20.00"),new BigDecimal("25.00"),new BigDecimal("12"),100,10);
        when(repository.save(any(Medicine.class))).thenAnswer(i -> { Medicine m=i.getArgument(0); m.setId(1L); return m; });
        var result=service.create(request);
        Assertions.assertEquals("Paracetamol",result.name());
        Assertions.assertEquals(1L,result.id());
    }
}
