package com.saj.billing.service;

import com.saj.billing.model.Customer;
import com.saj.billing.repository.CustomerRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final StorageService storageService;

    public CustomerService(CustomerRepository customerRepository, StorageService storageService) {
        this.customerRepository = customerRepository;
        this.storageService = storageService;
    }

    @Transactional
    public Customer getOrCreateCustomer(String name, String phone, String address, String village, String pinCode, String photoData) throws IOException {
        Optional<Customer> existing = Optional.empty();
        if (phone != null && !phone.trim().isEmpty()) {
            existing = customerRepository.findByPhone(phone.trim());
        }

        Customer customer;
        if (existing.isPresent()) {
            customer = existing.get();
            customer.setName(name);
            customer.setAddress(address);
            customer.setVillage(village);
            customer.setPinCode(pinCode);
            customer.setUpdatedAt(LocalDateTime.now());
        } else {
            String id = UUID.randomUUID().toString();
            customer = new Customer(id, name, phone, address, village, pinCode, null);
        }

        if (photoData != null && !photoData.trim().isEmpty()) {
            String savedPhotoPath = storageService.saveCustomerPhoto(customer.getId(), photoData);
            if (savedPhotoPath != null) {
                customer.setPhotoPath(savedPhotoPath);
            }
        }

        return customerRepository.save(customer);
    }

    public Optional<Customer> findById(String id) {
        return customerRepository.findById(id);
    }

    public byte[] getCustomerPhotoBytes(String id) throws IOException {
        Optional<Customer> opt = customerRepository.findById(id);
        if (opt.isPresent() && opt.get().getPhotoPath() != null) {
            java.io.File file = new java.io.File(opt.get().getPhotoPath());
            if (file.exists() && file.isFile()) {
                return java.nio.file.Files.readAllBytes(file.toPath());
            }
        }
        return null;
    }

    public List<Customer> searchByName(String name) {
        return customerRepository.findByNameContainingIgnoreCase(name);
    }
}

