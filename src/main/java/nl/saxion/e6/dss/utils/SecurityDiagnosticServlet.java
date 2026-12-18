package nl.saxion.e6.dss.utils;

import jakarta.inject.Inject;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.identitystore.openid.OpenIdContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.Serial;
import java.security.Principal;
import java.util.Map;
import java.util.Optional;

@WebServlet("/diag")
public class SecurityDiagnosticServlet extends HttpServlet {

    @Serial
    private static final long serialVersionUID = -6992665296465270134L;
    @Inject
    private SecurityContext securityContext;

    // Will be present when you use @OpenIdAuthenticationMechanismDefinition
    // If not using Jakarta Security OIDC, this remains null and we skip token info.
    @Inject
    private OpenIdContext oidc;

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        resp.setContentType("text/plain; charset=UTF-8");
        PrintWriter out = resp.getWriter();

        out.println("=== Security Diagnostic ===");
        out.println();

        // ---- Container principal & roles ----
        Principal p = req.getUserPrincipal();
        out.println("[Container principal]");
        out.println("HttpServletRequest.getUserPrincipal(): " + (p == null ? "null" : p.getName()));
        out.println("SecurityContext.getCallerPrincipal():  " +
                (securityContext.getCallerPrincipal() == null ? "null" : securityContext.getCallerPrincipal().getName()));
        out.println();

        // Test the roles you actually use in web.xml / @RolesAllowed
        out.println("[Role checks]");
        out.println("req.isUserInRole(\"admin\"): " + req.isUserInRole("admin"));
        out.println("req.isUserInRole(\"user\"):  " + req.isUserInRole("user"));
        out.println("securityContext.isCallerInRole(\"admin\"): " + securityContext.isCallerInRole("admin"));
        out.println("securityContext.isCallerInRole(\"user\"):  " + securityContext.isCallerInRole("user"));
        out.println();

        // ---- Request/auth attributes WildFly/Undertow may set ----
        out.println("[Request / Auth info]");
        out.println("AuthType: " + req.getAuthType()); // e.g., OIDC/JASPIC
        out.println("Method:   " + req.getMethod());
        out.println("URI:      " + req.getRequestURI());
        out.println();

        // ---- OIDC token / claims (only when using Jakarta Security OIDC) ----
        if (oidc != null) {
            out.println("[OIDC context]");
            try {
                String callerName = oidc.getSubject(); // often preferred_username or email if configured
                out.println("oidc.getCallerName(): " + callerName);

                // ID token claims are usually stable; access token may contain roles/permissions
                Map<String, Object> idClaims = oidc.getIdentityToken() != null ? oidc.getIdentityToken().getClaims() : Map.of();
                Map<String, Object> atClaims = oidc.getAccessToken() != null ? oidc.getAccessToken().getClaims() : Map.of();

                out.println();
                out.println("Selected ID Token claims:");
                dumpClaim(out, idClaims, "sub");
                dumpClaim(out, idClaims, "email");
                dumpClaim(out, idClaims, "preferred_username");
                dumpClaim(out, idClaims, "groups");
                out.println();

                out.println("Selected Access Token claims:");
                dumpClaim(out, atClaims, "scope");
                dumpClaim(out, atClaims, "roles");
                dumpClaim(out, atClaims, "groups");
                dumpClaim(out, atClaims, "realm_access");      // some providers
                dumpClaim(out, atClaims, "resource_access");   // some providers
                out.println();

                // If you rely on redirect-to-original-resource
                Optional<String> orig = oidc.getStoredValue(req, resp, "openid.original.request");
                out.println("Stored original request (if any): " + orig.orElse("<none>"));
            } catch (Throwable t) {
                out.println("OIDC context present but failed to read claims: " + t);
            }
        } else {
            out.println("[OIDC context]");
            out.println("OpenIdContext is not available (not using Jakarta Security OIDC or injection failed).");
        }

        out.println();
        out.println("=== End diagnostics ===");
    }

    private void dumpClaim(PrintWriter out, Map<String, Object> claims, String name) {
        out.println("  " + name + ": " + (claims.getOrDefault(name, "<absent>")));
    }
}
