package com.eshghi.spring_boot_rest.repo;

import org.springframework.data.jpa.repository.JpaRepository;

import com.eshghi.spring_boot_rest.model.AppUser;

public interface AppUserRepo extends JpaRepository<AppUser, Long> {
    AppUser findByUsername(String username);

    AppUser findByProviderAndProviderId(String provider, String providerId);

    AppUser findByEmail(String email);
}
