package com.eshghi.spring_boot_rest.model;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Data
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String username;

    /**
     * Password BCrypt per utenti LOCAL. Null (o password random inutilizzabile)
     * per utenti creati via OAuth: non fanno login con username/password.
     */
    @Column(nullable = true)
    private String password;

    @Column(nullable = false)
    private String role;

    /** LOCAL | GOOGLE | GITHUB ... (null su righe vecchie → trattato come LOCAL) */
    @Column
    private String provider = "LOCAL";

    /** ID univoco lato provider (es. claim "sub" di Google). Null se LOCAL. */
    @Column
    private String providerId;

    @Column
    private String email;

}
