package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.servlet.http.HttpSession;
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
//        var nameClaim = openIdContext.getClaims().getName();
//        return nameClaim.orElse(null);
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
}