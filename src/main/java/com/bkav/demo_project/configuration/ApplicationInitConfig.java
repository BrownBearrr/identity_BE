package com.bkav.demo_project.configuration;

import com.bkav.demo_project.entity.Customer;
import com.bkav.demo_project.enums.Role;
import com.bkav.demo_project.repository.CustomerRepository;
import com.bkav.demo_project.repository.RoleRepository;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.experimental.FieldDefaults;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;


@RequiredArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE, makeFinal = true)
@Configuration
@Slf4j
public class ApplicationInitConfig {
    PasswordEncoder passwordEncoder ;
    CustomerRepository customerRepository;
    RoleRepository roleRepository;

    @Bean
    ApplicationRunner applicationRunner() {
        log.info("Init application..............");
        return args -> {

            if(roleRepository.findById("ADMIN").isEmpty()) {
                com.bkav.demo_project.entity.Role role =com.bkav.demo_project.entity.Role.builder()
                        .name("ADMIN")
                        .build() ;

                roleRepository.save(role) ;
                log.warn("ADMIN role has been create");
            }

            if(customerRepository.findByCustomername("admin").isEmpty()) {

                Customer customer = new Customer() ;

                List<String> rolesString = new ArrayList<>();
                rolesString.add(Role.ADMIN.name());
                var roles = roleRepository.findAllById(rolesString);

                customer = Customer.builder()
                        .customername("admin")
                        .password(passwordEncoder.encode("admin"))
                        .roles(new HashSet<>(roles))
                        .build();

                customerRepository.save(customer) ;
                log.warn("admin user has been create with default password : admin , please change it ");
            }
        } ;
    }
}
