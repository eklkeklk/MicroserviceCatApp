package dataAccess.models;

import lombok.AllArgsConstructor;
import org.springframework.security.core.GrantedAuthority;

@AllArgsConstructor
public enum Role implements GrantedAuthority {

    USER("USER"),
    ADMIN("ADMIN");
    private final String authority;

    @Override
    public String getAuthority() {
        return authority;
    }

}
