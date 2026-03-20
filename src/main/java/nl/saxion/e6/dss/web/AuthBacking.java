package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.servlet.http.HttpSession;
import nl.saxion.e6.dss.domain.User;
import org.wildfly.security.soteria.original.OpenIdContextImpl;

import java.io.Serial;
import java.io.Serializable;
import java.util.Optional;

@Named
@RequestScoped
public class AuthBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = 4504200361751115512L;

    @Inject
    private SecurityContext securityContext;

    @Inject
    private OpenIdContextImpl openIdContext;

    @Inject
    private HttpSession session;

    public boolean isAuthenticated() {
        var scopt = Optional.ofNullable(securityContext.getCallerPrincipal());
        return scopt.isPresent() && !scopt.get().getName().equals("anonymous");
    }

    public String getCurrentIdentityName() {
        var name = Optional.ofNullable(securityContext.getCallerPrincipal().getName());
        return name.orElse(null);
    }


    public boolean hasAdminRole() {
        return securityContext.isCallerInRole("admin");
    }

    public String logout() {
        if (session != null) {
            session.invalidate();
        }
        return "index.xhtml?faces-redirect=true";
    }

    public User createFromSecurityContext() {
        var issuer = openIdContext.getAccessToken().getJwtClaims().getIssuer();
//        var email = openIdContext.getClaims().getEmail();
        var email = Optional.ofNullable(securityContext.getCallerPrincipal().getName());
        if (issuer.isEmpty()) {
            throw new IllegalStateException("No issuer found in OpenID token");
        }
        if (email.isEmpty()) {
            throw new IllegalStateException("No email address defined in security context");
        }
        return new User(email.get(), issuer.get());
    }
}