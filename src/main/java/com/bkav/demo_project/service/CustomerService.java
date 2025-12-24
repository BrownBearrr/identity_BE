package com.bkav.demo_project.service;

import com.bkav.demo_project.dto.request.CustomerCreationRequest;
import com.bkav.demo_project.dto.request.CustomerUpdateRequest;
import com.bkav.demo_project.dto.request.CustomerUpdateRoleRequest;
import com.bkav.demo_project.dto.response.CustomerResponse;
import com.bkav.demo_project.entity.Customer;
import com.bkav.demo_project.enums.Role;
import com.bkav.demo_project.exception.AppException;
import com.bkav.demo_project.exception.ErrorCode;
import com.bkav.demo_project.mapper.CustomerMapper;
import com.bkav.demo_project.repository.CustomerRepository;
import com.bkav.demo_project.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PostAuthorize;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


@Slf4j
@Service
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerService {
    @Autowired
    private RoleRepository roleRepository;
    @Autowired
    private CustomerRepository customerRepository ;
    @Autowired
    private CustomerMapper customerMapper ;

    public CustomerResponse createRequest(CustomerCreationRequest request) {

       if(customerRepository.existsByCustomername(request.getCustomername())) throw new AppException(ErrorCode.CUSTOMER_EXIXTED);

        Customer customer= customerMapper.toCustomer(request) ;
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder(10) ;
        customer.setPassword(passwordEncoder.encode(request.getPassword()));

        List<String> rolesString = new ArrayList<>() ;
        rolesString.add(Role.CUSTOMER.name()) ;
        var roles = roleRepository.findAllById(rolesString) ;
        customer.setRoles((new HashSet<>(roles)));

        customer = customerRepository.save(customer) ;
        return customerMapper.toCustomerResponse(customer) ;

    }
    //    @PreAuthorize("hasAuthority('READING_POST')")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CustomerResponse> getCustomers(){
        return customerRepository.findAll().stream().map(customerMapper :: toCustomerResponse).toList() ;
    }

    @PostAuthorize("returnObject.customername == authentication.name")
    public CustomerResponse getCustomer (String id){
        return customerMapper.toCustomerResponse(customerRepository.findById(id).orElseThrow(() ->new AppException(ErrorCode.CUSTOMER_NOTFOUND)));
    }

    public CustomerResponse getMyInfo() {
        var context = SecurityContextHolder.getContext(); // / Chứa các thông tin của đối tượng xác thực sau khi xử lý token
        String name = context.getAuthentication().getName(); // / ánh xạ đến subject trong token

        Customer customer = customerRepository.findByCustomername(name).orElseThrow(() -> new AppException(ErrorCode.UN_AUTHENTICATED));
        return customerMapper.toCustomerResponse(customer);
    }

    public CustomerResponse updateCustomer(String id , CustomerUpdateRequest request) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOTFOUND));
        customerMapper.updateCustomer(customer , request);
        return customerMapper.toCustomerResponse(customerRepository.save(customer)) ;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public CustomerResponse updateCustomerRole(String id , CustomerUpdateRoleRequest request) {
        Customer customer = customerRepository.findById(id).orElseThrow(() -> new AppException(ErrorCode.CUSTOMER_NOTFOUND));
        customerMapper.updateCustomerRole(customer , request);
        var roles = roleRepository.findAllById(request.getRoles()) ;
        customer.setRoles(new HashSet<>(roles));
        return customerMapper.toCustomerResponse(customerRepository.save(customer)) ;
    }
    @PreAuthorize("hasRole('ADMIN')")
    public void deleteCustomer(String id ) {
        customerRepository.deleteById(id);
    }

}
