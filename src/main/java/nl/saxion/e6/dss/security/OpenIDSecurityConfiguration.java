package nl.saxion.e6.dss.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.authentication.mechanism.http.OpenIdAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.ClaimsDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.LogoutDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.PromptType;
import org.eclipse.microprofile.config.inject.ConfigProperty;

@OpenIdAuthenticationMechanismDefinition(
        clientId = "${oidConfig.clientID}",
        clientSecret = "${oidConfig.clientSecret}",
        redirectURI = "${baseURL}/oauth-callback.xhtml",
        // Bug: redirect to jsf page without request parameters causes a NPE (wildfly 36).
        // Add a servlet to do the redirect ourselves.
        redirectToOriginalResource = false,
        scope = {"openid", "email", "profile"},
        prompt = PromptType.LOGIN,
        providerURI = "${oidConfig.providerUri}",
        jwksReadTimeout = 10_000,
        jwksConnectTimeout = 10_000,
        claimsDefinition = @ClaimsDefinition(callerNameClaim = "email"),
        logout = @LogoutDefinition(redirectURI = "${baseURL}/index.xhtml"),
        useNonce = false,
        tokenAutoRefresh = true


)
@Named("oidConfig")
@ApplicationScoped
public class OpenIDSecurityConfiguration {
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.security.openid.clientId")
    private String clientID;
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.security.openid.clientSecret")
    private String clientSecret;
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.security.openid.provider.uri")
    private String providerUri;
    @Inject
    @ConfigProperty(name = "nl.saxion.e6.dss.security.openid.custom.admins")
    private String admins;

    public String getClientID() {
        return clientID;
    }

    public String getClientSecret() {
        return clientSecret;
    }

    public String getProviderUri() {
        return providerUri;
    }

    public String[] getAdmins() {
        return admins.split("\\s+");
    }
}