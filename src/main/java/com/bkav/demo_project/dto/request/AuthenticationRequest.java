package com.bkav.demo_project.dto.request;


import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE) // /  thiết lập access modifier mặc định

public class AuthenticationRequest {
    String username;
    String password;
}
