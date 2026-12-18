package nl.saxion.e6.dss.security;

import jakarta.inject.Inject;
import jakarta.security.enterprise.authentication.mechanism.http.openid.OpenIdConstant;
import jakarta.security.enterprise.identitystore.openid.OpenIdContext;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.Serial;
import java.util.Optional;

@WebServlet("/oauth-callback.xhtml")
public class OAuthCallbackServlet extends HttpServlet {
    @Serial
    private static final long serialVersionUID = -176440511958288239L;
    @Inject
    private OpenIdContext context;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        if (context != null) {
            Optional<String> originalRequest = context.getStoredValue(request, response, OpenIdConstant.ORIGINAL_REQUEST);
            if (originalRequest.isEmpty()) {
                throw new ServletException("No original request url found");
            }
            String originalRequestString = originalRequest.get();
            response.sendRedirect(originalRequestString);
        }
    }
}
