package com.ducquyet.combine.role;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class RoleService {
    private final RoleRepository roleRepository;
    List<Role> getAllRoles() {
        log.info("roles is");
        return roleRepository.findAll();
    }
}
