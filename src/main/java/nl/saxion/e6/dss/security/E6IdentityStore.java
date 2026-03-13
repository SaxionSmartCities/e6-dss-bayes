package nl.saxion.e6.dss.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.security.enterprise.identitystore.CredentialValidationResult;
import jakarta.security.enterprise.identitystore.IdentityStore;
import jakarta.security.enterprise.identitystore.openid.OpenIdContext;
import nl.saxion.e6.dss.OpenIDSecurityConfiguration;

import java.util.Arrays;
import java.util.EnumSet;
import java.util.LinkedHashSet;
import java.util.Set;

@ApplicationScoped
public class E6IdentityStore implements IdentityStore {
    @Inject
    OpenIdContext oidc;

    @Inject()
    OpenIDSecurityConfiguration oidcConfig;

    @Override
    public Set<ValidationType> validationTypes() {
        return EnumSet.of(ValidationType.PROVIDE_GROUPS);
    }

    @Override
    public Set<String> getCallerGroups(CredentialValidationResult result) {
        // Prefer access token for roles; fall back to ID token if needed
        Set<String> groups = new LinkedHashSet<>();
        if (Arrays.stream(oidcConfig.getAdmins()).anyMatch(s -> s.equalsIgnoreCase(result.getCallerPrincipal().getName()))) {
            groups.add("admin");
        } else {
            groups.add("user");
        }
        return groups;
    }

}