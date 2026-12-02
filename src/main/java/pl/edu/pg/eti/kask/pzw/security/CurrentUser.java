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

@Named
@RequestScoped
public class CurrentUser {

    private static final String SSO_COOKIE = "LtpaToken2";

    private final SecurityContext securityContext;

    private final OpenIdContext openIdContext;

    protected CurrentUser() {
        this(null, null);
    }

    @Inject
    public CurrentUser(SecurityContext securityContext, OpenIdContext openIdContext) {
        this.securityContext = securityContext;
        this.openIdContext = openIdContext;
    }

    public String getLogin() {
        Principal principal = securityContext.getCallerPrincipal();
        return principal == null ? null : principal.getName();
    }

    public boolean isAdmin() {
        return securityContext.isCallerInRole(UserRoles.ADMIN);
    }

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
