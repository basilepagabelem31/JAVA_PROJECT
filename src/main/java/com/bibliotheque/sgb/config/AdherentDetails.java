package com.bibliotheque.sgb.config;

import com.bibliotheque.sgb.model.Adherent;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;

public class AdherentDetails implements UserDetails {

    private final Adherent adherent;

    public AdherentDetails(Adherent adherent) {
        this.adherent = adherent;
    }

    public Adherent getAdherent() {
        return adherent;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return java.util.Collections.singletonList(() -> "ROLE_ADHERENT");
    }

    @Override
    public String getPassword() {
        return adherent.getPassword();
    }

    @Override
    public String getUsername() {
        return adherent.getEmail();
    }

    @Override
    public boolean isAccountNonExpired() { return true; }

    @Override
    public boolean isAccountNonLocked() { return true; }

    @Override
    public boolean isCredentialsNonExpired() { return true; }

    @Override
    public boolean isEnabled() { return true; }
}
