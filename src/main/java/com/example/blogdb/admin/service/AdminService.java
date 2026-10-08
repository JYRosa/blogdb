package com.example.blogdb.admin.service;

import com.example.blogdb.admin.dto.AdminSignupRequest;
import com.example.blogdb.admin.entity.Admin;
import com.example.blogdb.admin.entity.AdminRole;
import com.example.blogdb.admin.repository.AdminRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.example.blogdb.admin.dto.AdminLoginInfo;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class AdminService {

    private final AdminRepository adminRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public void createInitialAdmin(AdminSignupRequest request) {
        if (adminRepository.count() > 0) {
            throw new IllegalStateException(
                    "현재는 관리자계정 생성이 불가능합니다"
            );
        }

        request.validate();

        String passwordHash =
                passwordEncoder.encode(request.password());

        Admin admin = new Admin(
                request.username(),
                passwordHash,
                AdminRole.MAIN_ADMIN
        );

        adminRepository.save(admin);
    }

    public Optional<AdminLoginInfo> authenticate(
            String username,
            String password
    ) {
        if (username == null || username.isBlank()
                || password == null || password.isBlank()) {
            return Optional.empty();
        }

        return adminRepository.findByUsername(username)
                .filter(admin -> passwordEncoder.matches(
                        password,
                        admin.getPasswordHash()
                ))
                .map(admin -> new AdminLoginInfo(
                        admin.getId(),
                        admin.getUsername(),
                        admin.getRole()
                ));
    }

    public long countAdmins() {
        return adminRepository.count();
        }
}