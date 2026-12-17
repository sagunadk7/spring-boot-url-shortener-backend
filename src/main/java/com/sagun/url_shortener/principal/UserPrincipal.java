package com.sagun.url_shortener.principal;

import com.sagun.url_shortener.entity.User;
import lombok.Getter;
import org.jspecify.annotations.Nullable;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

@Getter
public class UserPrincipal implements UserDetails {

    private Long userId;
    private String firstName;
    private String username;
    private String passwordHash;
    private List<SimpleGrantedAuthority> roles;

    public static UserPrincipal from(User user){
        UserPrincipal principal = new UserPrincipal();
        principal.userId=user.getId();
        principal.firstName=user.getFirstName();
        principal.username=user.getUsername();
        principal.passwordHash=user.getPasswordHash();
        principal.roles=List.of();
        return principal;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return roles ;
    }

    @Override
    public @Nullable String getPassword() {
        return this.passwordHash;
    }

    @Override
    public String getUsername() {
        return this.username;
    }
}
