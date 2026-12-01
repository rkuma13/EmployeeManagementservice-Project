package com.pharmacypro.config;

import com.pharmacypro.entity.Medicine;
import com.pharmacypro.entity.MedicineBatch;
import com.pharmacypro.repository.MedicineBatchRepository;
import com.pharmacypro.repository.MedicineRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;

@Component
public class InventoryDataInitializer implements CommandLineRunner {
    private final MedicineRepository repository;
    private final MedicineBatchRepository batchRepository;

    public InventoryDataInitializer(MedicineRepository repository, MedicineBatchRepository batchRepository) {
        this.repository = repository;
        this.batchRepository = batchRepository;
    }

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (repository.count() > 0) {
            repository.findAll().forEach(medicine -> {
                if (batchRepository.findByMedicineIdAndBatchNumber(medicine.getId(), medicine.getBatchNumber()).isEmpty()) {
                    MedicineBatch batch = new MedicineBatch();
                    batch.setMedicine(medicine);
                    batch.setBatchNumber(medicine.getBatchNumber());
                    batch.setExpiryDate(medicine.getExpiryDate());
                    batch.setPurchasePrice(medicine.getPurchasePrice());
                    batch.setQuantity(medicine.getQuantity());
                    batchRepository.save(batch);
                }
            });
            return;
        }

        ClassPathResource resource = new ClassPathResource("pharmacy_inventory_1000_rows.csv");
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(resource.getInputStream(), StandardCharsets.UTF_8))) {
            reader.readLine(); // header
            String line;
            int imported = 0;

            while ((line = reader.readLine()) != null) {
                String[] columns = line.split("[,\"]");
                if (columns.length < 14) {
                    continue;
                }

                String barcode = columns[6].trim();
                if (repository.findByBarcode(barcode).isPresent()) {
                    continue;
                }

                Medicine medicine = new Medicine();
                medicine.setName(columns[1].trim());
                medicine.setBarcode(barcode);
                medicine.setCategory(columns[13].trim());
                medicine.setBatchNumber(columns[5].trim());
                medicine.setExpiryDate(LocalDate.parse(columns[7].trim()));
                medicine.setPurchasePrice(new BigDecimal(columns[8].trim()));
                medicine.setSellingPrice(new BigDecimal(columns[9].trim()));
                medicine.setGstPercentage(new BigDecimal(columns[12].trim()));
                medicine.setQuantity(Integer.parseInt(columns[10].trim()));
                medicine.setMinimumStockLevel(Integer.parseInt(columns[11].trim()));

                repository.save(medicine);
                MedicineBatch batch = new MedicineBatch();
                batch.setMedicine(medicine);
                batch.setBatchNumber(medicine.getBatchNumber());
                batch.setExpiryDate(medicine.getExpiryDate());
                batch.setPurchasePrice(medicine.getPurchasePrice());
                batch.setQuantity(medicine.getQuantity());
                batchRepository.save(batch);

                imported++;
            }

            System.out.println("PharmacyPro inventory import complete: " + imported + " medicines added.");
        }
    }
}