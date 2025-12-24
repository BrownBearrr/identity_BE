package com.bkav.demo_project.dto.request;

import jakarta.validation.constraints.Size;
import lombok.*;
import lombok.experimental.FieldDefaults;


@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CustomerCreationRequest {

    @Size(min=4, message = "CUSTOMERNAME_INVALID")
    private String customername ;
    @Size(min=6, message = "PASSWORD_INVALID")
    private String password ;


}
