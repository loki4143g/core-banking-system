package com.company.cbs.customer.service;

import com.company.cbs.customer.dto.CustomerCreateRequest;
import com.company.cbs.customer.dto.CustomerResponse;
import com.company.cbs.customer.entity.Customer;
import com.company.cbs.customer.repository.CustomerRepository;
import com.company.cbs.exception.DuplicateResourceException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository){
        this.customerRepository = customerRepository;
    }

    @Transactional
    public CustomerResponse createCustomer(CustomerCreateRequest request){

        if(customerRepository.existsByEmail(request.email())){
            throw new DuplicateResourceException(
                    "Customer email already exists"
            );
        }

        String customerCode = "CUS" +
                UUID.randomUUID()
                        .toString()
                        .replace("-","")
                        .substring(0,12)
                        .toUpperCase();

        Customer customer = new Customer(
                customerCode,
                request.name(),
                request.email(),
                request.phone()
        );

        Customer savedCustomer = customerRepository.save(customer);

        return mapToResponse(savedCustomer);
    }

    private CustomerResponse mapToResponse(Customer customer){
        return new CustomerResponse(
                customer.getId(),
                customer.getCustomerCode(),
                customer.getName(),
                customer.getEmail(),
                customer.getPhone(),
                customer.getCreatedAt()
        );
    }
}
