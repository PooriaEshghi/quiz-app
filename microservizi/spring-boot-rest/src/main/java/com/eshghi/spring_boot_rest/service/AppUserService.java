package com.eshghi.spring_boot_rest.service;

import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.eshghi.spring_boot_rest.model.AppUser;
import com.eshghi.spring_boot_rest.repo.AppUserRepo;


@Service
public class AppUserService implements UserDetailsService {
    
    private final AppUserRepo appUserRepo;
    private final PasswordEncoder passwordEncoder;

    public AppUserService(AppUserRepo appUserRepo, PasswordEncoder passwordEncoder) {
        this.appUserRepo = appUserRepo;
        this.passwordEncoder = passwordEncoder;
    }

    public AppUser createUser(AppUser user) {
        if (user.getProvider() == null || user.getProvider().isBlank()) {
            user.setProvider("LOCAL");
        }
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        return appUserRepo.save(user);
    }

    /**
     * Crea (o recupera) un utente autenticato via OAuth.
     * Username: email se presente, altrimenti {@code provider_providerId}.
     */
    public AppUser findOrCreateOAuthUser(String provider, String providerId, String email, String displayName) {
        AppUser existing = appUserRepo.findByProviderAndProviderId(provider, providerId);
        if (existing != null) {
            return existing;
        }

        AppUser user = new AppUser();
        user.setProvider(provider);
        user.setProviderId(providerId);
        user.setEmail(email);
        user.setRole("USER");
        // Password random: l'utente OAuth non deve poter fare login locale per caso.
        user.setPassword(passwordEncoder.encode(java.util.UUID.randomUUID().toString()));

        String baseUsername = (email != null && !email.isBlank())
                ? email
                : provider.toLowerCase() + "_" + providerId;
        user.setUsername(uniqueUsername(baseUsername));

        return appUserRepo.save(user);
    }

    private String uniqueUsername(String base) {
        String candidate = base;
        int i = 1;
        while (appUserRepo.findByUsername(candidate) != null) {
            candidate = base + "_" + i++;
        }
        return candidate;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = appUserRepo.findByUsername(username);
        if (u == null) {
            throw new UsernameNotFoundException("Utente non trovato: " + username);
        }
        // Normalizza il ruolo: i ruoli in Spring sono case-sensitive e
        // .roles() aggiunge da solo il prefisso ROLE_. Portiamo in maiuscolo
        // e togliamo un eventuale "ROLE_" già presente, così "admin", "Admin"
        // o "ROLE_ADMIN" nel DB producono tutti l'authority corretta ROLE_ADMIN.
        String role = u.getRole().toUpperCase().replaceFirst("^ROLE_", "");

        String password = u.getPassword() != null
                ? u.getPassword()
                : passwordEncoder.encode("oauth-no-password");

        return User.withUsername(u.getUsername())
                .password(password)
                .roles(role)                  // "ADMIN" → ROLE_ADMIN
                .build();
    }

    public Authentication authenticate(String username, String password) {
        AppUser u = appUserRepo.findByUsername(username);
        if (u == null) {
            throw new BadCredentialsException("Credenziali non valide");
        }
        // Utenti solo-OAuth: non accettare login password.
        if (u.getProvider() != null && !"LOCAL".equalsIgnoreCase(u.getProvider())) {
            if (u.getPassword() == null) {
                throw new BadCredentialsException("Questo account usa il login " + u.getProvider());
            }
        }
        UserDetails userDetails = loadUserByUsername(username);
        if (userDetails.getPassword() == null
                || !passwordEncoder.matches(password, userDetails.getPassword())) {
            throw new BadCredentialsException("Credenziali non valide");
        }
        return new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
    }

}
