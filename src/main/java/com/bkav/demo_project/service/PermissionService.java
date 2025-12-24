package com.bkav.demo_project.service;

import com.bkav.demo_project.dto.request.PermissionRequest;
import com.bkav.demo_project.dto.response.PermissionResponse;
import com.bkav.demo_project.entity.Permission;
import com.bkav.demo_project.mapper.PermissionMapper;
import com.bkav.demo_project.repository.PermissionRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
public class PermissionService {
    PermissionMapper permissionMapper ;
    PermissionRepository permissionRepository ;
    @PreAuthorize("hasRole('ADMIN')")
    public PermissionResponse create(PermissionRequest request) {
        Permission permission = permissionMapper.toPermission(request) ;
        permission = permissionRepository.save(permission) ;
        return permissionMapper.toPermissionResponse(permission) ;
    }
    @PreAuthorize("hasRole('ADMIN')")
    public List<PermissionResponse> getAll() {
        var permission = permissionRepository.findAll();
        return permission.stream().map(permissionMapper::toPermissionResponse).toList();
    }
    @PreAuthorize("hasRole('ADMIN')")
    public void delete(String permission) {
        permissionRepository.deleteById(permission);
    }
}
