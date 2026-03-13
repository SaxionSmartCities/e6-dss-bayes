package nl.saxion.e6.dss.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import org.wildfly.security.soteria.original.OpenIdContextImpl;

import java.io.Serial;
import java.io.Serializable;
import java.util.Optional;

@Named
@RequestScoped
public class AuthController implements Serializable {
    @Serial
    private static final long serialVersionUID = 4504200361751115512L;

    @Inject
    SecurityContext securityContext;

    @Inject
    OpenIdContextImpl openIdContext;

    public boolean isAuthenticated() {
        return Optional.ofNullable(securityContext.getCallerPrincipal()).
                isPresent();
    }

    public String getCurrentIdentityName() {
        var nameClaim = openIdContext.getClaims().getName();
        return nameClaim.orElse(null);
    }

    public boolean hasAdminRole() {
        return securityContext.isCallerInRole("admin");
    }
}