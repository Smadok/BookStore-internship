package com.shop.web.services;

import com.shop.web.dto.RegistrationDto;
import com.shop.web.models.Role;
import com.shop.web.models.UserEntity;
import com.shop.web.repository.RoleRepository;
import com.shop.web.repository.UserRepository;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UserServiceImplTests {
    @Test
    void grantsAdministratorRoleToFirstAccount() {
        UserRepository userRepository = mock(UserRepository.class);
        RoleRepository roleRepository = mock(RoleRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        UserServiceImpl userService = new UserServiceImpl(userRepository, roleRepository, passwordEncoder);

        given(userRepository.count()).willReturn(0L);
        given(roleRepository.findByName("ADMIN")).willReturn(null);
        given(roleRepository.save(any(Role.class))).willAnswer(invocation -> invocation.getArgument(0));
        given(passwordEncoder.encode("123")).willReturn("encoded-password");

        RegistrationDto registration = new RegistrationDto();
        registration.setUsername("first-owner");
        registration.setEmail("owner@example.com");
        registration.setPassword("123");
        userService.saveUser(registration);

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());
        Assertions.assertEquals("ADMIN", userCaptor.getValue().getRoles().get(0).getName());
    }

    @Test
    void createsUserRoleWhenItDoesNotExist() {
        UserRepository userRepository = mock(UserRepository.class);
        RoleRepository roleRepository = mock(RoleRepository.class);
        PasswordEncoder passwordEncoder = mock(PasswordEncoder.class);
        UserServiceImpl userService = new UserServiceImpl(userRepository, roleRepository, passwordEncoder);

        given(userRepository.count()).willReturn(1L);
        given(roleRepository.findByName("USER")).willReturn(null);
        given(roleRepository.save(any(Role.class))).willAnswer(invocation -> invocation.getArgument(0));
        given(passwordEncoder.encode("123")).willReturn("encoded-password");

        RegistrationDto registration = new RegistrationDto();
        registration.setUsername("aaa");
        registration.setEmail("aaa@example.com");
        registration.setPassword("123");
        userService.saveUser(registration);

        ArgumentCaptor<Role> roleCaptor = ArgumentCaptor.forClass(Role.class);
        verify(roleRepository).save(roleCaptor.capture());
        Assertions.assertEquals("USER", roleCaptor.getValue().getName());

        ArgumentCaptor<UserEntity> userCaptor = ArgumentCaptor.forClass(UserEntity.class);
        verify(userRepository).save(userCaptor.capture());
        Assertions.assertEquals("USER", userCaptor.getValue().getRoles().get(0).getName());
    }
}