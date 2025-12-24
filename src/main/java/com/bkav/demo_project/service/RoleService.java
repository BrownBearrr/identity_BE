package com.bkav.demo_project.service;

import com.bkav.demo_project.dto.request.RoleRequest;
import com.bkav.demo_project.dto.request.RoleUpdateRequest;
import com.bkav.demo_project.dto.response.RoleResponse;
import com.bkav.demo_project.entity.Role;
import com.bkav.demo_project.exception.AppException;
import com.bkav.demo_project.exception.ErrorCode;
import com.bkav.demo_project.mapper.RoleMapper;
import com.bkav.demo_project.repository.PermissionRepository;
import com.bkav.demo_project.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class RoleService {
    RoleRepository roleRepository ;
    PermissionRepository permissionRepository;
    RoleMapper roleMapper ;

    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse create(RoleRequest request) {
        Role role = roleMapper.toRole(request) ;
        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions(new HashSet<>(permissions));
        role = roleRepository.save(role) ;
        return roleMapper.toRoleResponse(role) ;
    }
//    @PreAuthorize("hasAuthority('READING_POST')")
    @PreAuthorize("hasRole('ADMIN')")
    public List<RoleResponse> getAll() {
        var roles = roleRepository.findAll() ;
        return roles.stream().map(roleMapper::toRoleResponse).toList() ;
    }

    public void delete(String role) {
        roleRepository.deleteById(role);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public RoleResponse updateRole(String roleId , RoleUpdateRequest request) {
        Role role = roleRepository.findById(roleId).orElseThrow(() -> new AppException(ErrorCode.ROLE_NOTFOUND)) ;
        roleMapper.updateRole(role , request);
        var permissions = permissionRepository.findAllById(request.getPermissions());
        role.setPermissions((new HashSet<>(permissions)));
        return roleMapper.toRoleResponse(roleRepository.save(role)) ;
    }
}
