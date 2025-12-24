package com.bkav.demo_project.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)

public class CustomerResponse {
    String id;
    String customername ;
    Set<RoleResponse> roles;
}
