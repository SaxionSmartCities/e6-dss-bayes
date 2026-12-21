package nl.saxion.e6.dss.web;

import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.identitystore.openid.AccessToken;
import jakarta.security.enterprise.identitystore.openid.JwtClaims;
import jakarta.security.enterprise.identitystore.openid.OpenIdContext;
import jakarta.servlet.http.HttpSession;
import nl.saxion.e6.dss.domain.User;
import org.slf4j.Logger;

import java.io.Serial;
import java.io.Serializable;
import java.util.Optional;

@Named
@RequestScoped
public class AuthBacking implements Serializable {
    @Serial
    private static final long serialVersionUID = 4504200361751115512L;

    @Inject
    private Logger log;

    @Inject
    private SecurityContext securityContext;

    @Inject
    private OpenIdContext openIdContext;

    @Inject
    private HttpSession session;

    public boolean isAuthenticated() {
        var scopt = Optional.ofNullable(securityContext.getCallerPrincipal());
        return scopt.isPresent() && !scopt.get().getName().equals("anonymous");
    }

    public String getCurrentIdentityName() {
        var name = Optional.ofNullable(securityContext.getCallerPrincipal().getName());
        var at = Optional.ofNullable(openIdContext.getAccessToken());
        if (at.isPresent()) {
            var expTime = at.get().getJwtClaims().getExpirationTime();
            expTime.ifPresent(instant -> log.debug("Access token expires at: {}", instant));
        }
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
        Optional<AccessToken> at = Optional.ofNullable(openIdContext.getAccessToken());
        if (at.isEmpty()) {
            throw new IllegalStateException("No access token");
        }
        JwtClaims jwtClaims = at.get().getJwtClaims();
        var issuer = jwtClaims.getIssuer();
        var subject = jwtClaims.getSubject();
//        var email = at.get().getClaim("email");
        // See @OpenIdAuthenticationMechanismDefinition CallerNameClaim = email
        var email = Optional.ofNullable(securityContext.getCallerPrincipal().getName());
        if (issuer.isEmpty()) {
            throw new IllegalStateException("No issuer found in access token");
        }
        if (subject.isEmpty()) {
            throw new IllegalStateException("No subject defined in token");
        }
        if (email.isEmpty()) {
            throw new IllegalStateException("No email address defined in security context");
        }
        return new User(issuer.get(), subject.get(), email.get());
    }
}