package com.bkav.demo_project.dto.response;

import lombok.*;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE) // /  thiết lập access modifier mặc định
public class AuthenticationResponse {
    String token ;
    boolean authenticated;

}
