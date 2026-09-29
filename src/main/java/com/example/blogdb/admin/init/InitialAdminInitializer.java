package com.example.blogdb.admin.init;

import com.example.blogdb.admin.domain.Admin;
import com.example.blogdb.admin.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 애플리케이션 시작 시 초기 관리자 계정이 없으면 생성한다.
 */
@Component
@RequiredArgsConstructor
public class InitialAdminInitializer implements ApplicationRunner {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;
    private final InitialAdminProperties properties;

    @Override
    public void run(ApplicationArguments args) {
        if (adminRepository.existsByUsername(properties.username())) {
            return;
        }

        adminRepository.save(new Admin(properties.username(), passwordEncoder.encode(properties.password())));
    }
}
