package com.demo.Service;

import com.demo.Entity.Customer;
import com.demo.repo.CustomerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

        @Autowired
        private CustomerRepository customerRepository;

        public Customer saveCustomer(Customer customer){

            return customerRepository.save(customer);
        }
}
