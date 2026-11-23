package pl.edu.pg.eti.kask.pzw.security;

import jakarta.enterprise.context.RequestScoped;
import jakarta.faces.context.ExternalContext;
import jakarta.faces.context.FacesContext;
import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.security.enterprise.SecurityContext;
import jakarta.security.enterprise.identitystore.openid.OpenIdContext;
import jakarta.servlet.http.HttpServletRequest;
import pl.edu.pg.eti.kask.pzw.user.entity.UserRoles;

import java.io.IOException;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.Principal;
import java.util.Map;

/**
 * The logged-in user as seen by the views: name in the page header, role deciding which controls are shown, logout.
 */
@Named
@RequestScoped
public class CurrentUser {

    /**
     * Default name of the Open Liberty single sign-on cookie.
     */
    private static final String SSO_COOKIE = "LtpaToken2";

    private final SecurityContext securityContext;

    private final OpenIdContext openIdContext;

    /**
     * Required by CDI to create a client proxy.
     */
    protected CurrentUser() {
        this(null, null);
    }

    @Inject
    public CurrentUser(SecurityContext securityContext, OpenIdContext openIdContext) {
        this.securityContext = securityContext;
        this.openIdContext = openIdContext;
    }

    /**
     * @return login of the current user, {@code null} if nobody is logged in
     */
    public String getLogin() {
        Principal principal = securityContext.getCallerPrincipal();
        return principal == null ? null : principal.getName();
    }

    public boolean isAdmin() {
        return securityContext.isCallerInRole(UserRoles.ADMIN);
    }

    /**
     * Ends the session in the application and at the identity provider, otherwise the provider would log the same user
     * in again without asking for a password. The server keeps the login in its single sign-on cookie, so the cookie is
     * removed together with the session.
     */
    public void logout() throws IOException {
        FacesContext context = FacesContext.getCurrentInstance();
        ExternalContext external = context.getExternalContext();
        HttpServletRequest request = (HttpServletRequest) external.getRequest();
        String idToken = openIdContext.getIdentityToken().getToken();
        String application = "%s://%s:%d%s/".formatted(request.getScheme(), request.getServerName(),
                request.getServerPort(), request.getContextPath());
        external.invalidateSession();
        external.addResponseCookie(SSO_COOKIE, "", Map.of("maxAge", 0, "path", "/", "httpOnly", true));
        external.redirect(OpenIdConfiguration.PROVIDER + "/connect/logout?id_token_hint=" + encode(idToken)
                + "&post_logout_redirect_uri=" + encode(application));
        context.responseComplete();
    }

    private static String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }

}
