package com.bkav.demo_project.mapper;

import com.bkav.demo_project.dto.request.CustomerCreationRequest;
import com.bkav.demo_project.dto.request.CustomerUpdateRequest;
import com.bkav.demo_project.dto.request.CustomerUpdateRoleRequest;
import com.bkav.demo_project.dto.response.CustomerResponse;
import com.bkav.demo_project.entity.Customer;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CustomerMapper {
    Customer toCustomer(CustomerCreationRequest request) ;

    CustomerResponse toCustomerResponse(Customer customer ) ;

    void updateCustomer (@MappingTarget Customer customer , CustomerUpdateRequest request) ;

    @Mapping(target = "roles" , ignore = true)
    void updateCustomerRole(@MappingTarget Customer customer , CustomerUpdateRoleRequest request) ;
}
