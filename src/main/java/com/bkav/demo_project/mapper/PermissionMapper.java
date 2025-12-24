package com.bkav.demo_project.mapper;

import com.bkav.demo_project.dto.request.PermissionRequest;
import com.bkav.demo_project.dto.response.PermissionResponse;
import com.bkav.demo_project.entity.Permission;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface PermissionMapper {
    Permission toPermission(PermissionRequest request) ;

    PermissionResponse toPermissionResponse(Permission permission ) ;
}
