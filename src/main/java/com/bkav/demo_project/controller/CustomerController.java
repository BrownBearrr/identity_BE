package com.bkav.demo_project.controller;

import com.bkav.demo_project.dto.request.CustomerCreationRequest;
import com.bkav.demo_project.dto.request.CustomerUpdateRequest;
import com.bkav.demo_project.dto.request.CustomerUpdateRoleRequest;
import com.bkav.demo_project.dto.response.ApiResponse;
import com.bkav.demo_project.dto.response.CustomerResponse;
import com.bkav.demo_project.entity.Customer;
import com.bkav.demo_project.service.CustomerService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class CustomerController {
    @Autowired
    CustomerService customerService ;

    @PostMapping
    ApiResponse<CustomerResponse> createCustomer(@RequestBody @Valid CustomerCreationRequest request){
        ApiResponse<CustomerResponse> apiResponse = new ApiResponse<>() ;
        apiResponse.setResult(customerService.createRequest(request));
        return apiResponse ;
    }

    @GetMapping
    ApiResponse<List<CustomerResponse>> getCustomers () {
        ApiResponse<List<CustomerResponse>> apiResponse = new ApiResponse<>() ;
        apiResponse.setResult(customerService.getCustomers());
        return apiResponse ;
    }

    @GetMapping("/{customerId}")
    ApiResponse<CustomerResponse> getCustomer(@PathVariable String customerId) {
        ApiResponse<CustomerResponse> apiResponse = new ApiResponse<>() ;
        apiResponse.setResult(customerService.getCustomer(customerId) );
        return apiResponse ;
    }

    @GetMapping("/myInfo")
    ApiResponse<CustomerResponse> getMyInfo() {
        ApiResponse<CustomerResponse> apiResponse = new ApiResponse<>();

        apiResponse.setResult(customerService.getMyInfo());

        return apiResponse;
    }

    @PutMapping("/{customerId}")
    ApiResponse updateCustomer(@RequestBody CustomerUpdateRequest request, @PathVariable String customerId) {
        ApiResponse<CustomerResponse> apiResponse = new ApiResponse<>() ;
        apiResponse.setResult(customerService.updateCustomer(customerId , request));
        return apiResponse ;
    }

    @PutMapping("/{customerId}/role")
    ApiResponse updateCustomerRole(@RequestBody CustomerUpdateRoleRequest request, @PathVariable String customerId) {
        ApiResponse<CustomerResponse> apiResponse = new ApiResponse<>() ;
        apiResponse.setResult(customerService.updateCustomerRole(customerId , request));
        return apiResponse ;
    }

    @DeleteMapping("/{customerId}")
    ApiResponse deleteCustomer(@PathVariable String customerId) {
        customerService.deleteCustomer(customerId);
        ApiResponse<String> apiResponse = new ApiResponse<>() ;
        return apiResponse.builder()
                .result("customer has been deleted")
                .build();
    }
}
