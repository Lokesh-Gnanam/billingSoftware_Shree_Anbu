package com.saj.billing.controller;

import com.saj.billing.model.Customer;
import com.saj.billing.service.CustomerService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @GetMapping("/search")
    public ResponseEntity<List<Customer>> searchCustomers(@RequestParam(name = "name") String name) {
        return ResponseEntity.ok(customerService.searchByName(name));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Customer> getCustomer(@PathVariable String id) {
        return customerService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/{id}/photo")
    public ResponseEntity<byte[]> getCustomerPhoto(@PathVariable String id) {
        try {
            byte[] bytes = customerService.getCustomerPhotoBytes(id);
            if (bytes != null && bytes.length > 0) {
                return ResponseEntity.ok()
                        .contentType(org.springframework.http.MediaType.IMAGE_JPEG)
                        .body(bytes);
            }
        } catch (Exception ignored) {}
        return ResponseEntity.notFound().build();
    }
}

