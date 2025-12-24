package com.bkav.demo_project.mapper;

import com.bkav.demo_project.dto.request.RoleRequest;
import com.bkav.demo_project.dto.request.RoleUpdateRequest;
import com.bkav.demo_project.dto.response.RoleResponse;
import com.bkav.demo_project.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RoleMapper {
    @Mapping(target = "permissions", ignore = true)
    Role toRole(RoleRequest request) ;

    RoleResponse toRoleResponse(Role role) ;

    @Mapping(target = "permissions" , ignore = true)
    void updateRole(@MappingTarget Role role , RoleUpdateRequest request) ;
}
