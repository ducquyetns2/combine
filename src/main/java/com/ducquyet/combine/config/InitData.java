package com.ducquyet.combine.config;

import com.ducquyet.combine.exception.DataNotFoundException;
import com.ducquyet.combine.file.impl.FileStorageServiceImpl;
import com.ducquyet.combine.role.Role;
import com.ducquyet.combine.role.RoleEnum;
import com.ducquyet.combine.role.RoleRepository;
import com.ducquyet.combine.user.User;
import com.ducquyet.combine.user.UserRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Configuration
@RequiredArgsConstructor
public class InitData implements CommandLineRunner {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final FileStorageServiceImpl fileStorageService;
    @PostConstruct
    private void initRoles() {
        List<RoleEnum> roleEnums = List.of(RoleEnum.values());
        List<Role> roles = roleRepository.findByRoleIn(roleEnums);
        if (roles.isEmpty()) {
            Role userRole = Role.builder().role(RoleEnum.USER).build();
            Role editorRole = Role.builder().role(RoleEnum.EDITOR).build();
            Role adminRole = Role.builder().role(RoleEnum.ADMIN).build();
            roleRepository.saveAll(List.of(userRole, editorRole, adminRole));
        }
    }
    @Override
    public void run(String... args) throws Exception {
        // Init upload directory
        fileStorageService.deleteAll();
        fileStorageService.init();
        Role userRole=roleRepository.findByRole(RoleEnum.USER).get();
        // Init admin account
        List<Role> roles = roleRepository.findByRoleIn(List.of(RoleEnum.USER, RoleEnum.EDITOR, RoleEnum.ADMIN));
        if (roles.size() != 3) {
            throw new DataNotFoundException("Server has been fail in looking data");
        }
        User adminUser = User.builder()
                .username("Ducquyetns2")
                .email("anhday2000ok@gmail.com")
                .password(passwordEncoder.encode("Anhquy20"))
                .roles(new HashSet<>(roles))
                .isEnabled(true)
                .build();
        userRepository.save(adminUser);
    }
}
