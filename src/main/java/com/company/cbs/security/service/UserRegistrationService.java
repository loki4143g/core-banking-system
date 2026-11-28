package com.company.cbs.security.service;

import com.company.cbs.security.dto.UserRegistrationRequest;
import com.company.cbs.security.dto.UserRegistrationResponse;
import com.company.cbs.security.entity.AppRole;
import com.company.cbs.security.entity.AppUser;
import com.company.cbs.security.repository.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserRegistrationService {

    private final AppUserRepository appUserRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(AppUserRepository appUserRepository, PasswordEncoder passwordEncoder) {
        this.appUserRepository = appUserRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public UserRegistrationResponse registerUser(
            UserRegistrationRequest request){

        if(appUserRepository.existsByUsername(request.username())){
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        AppUser appUser = new AppUser();

        appUser.setUsername(request.username());

        String encodedPassword = passwordEncoder.encode(request.password());

        appUser.setPasswordHash(encodedPassword);
        appUser.setAppRole(AppRole.CUSTOMER);
        appUser.setEnabled(true);
        appUser.setAccountNonLocked(true);

        AppUser savedUser = appUserRepository.save(appUser);

        return new UserRegistrationResponse(
                savedUser.getId(),
                savedUser.getUsername(),
                savedUser.getAppRole().name(),
                savedUser.isEnabled()
        );
    }

}
