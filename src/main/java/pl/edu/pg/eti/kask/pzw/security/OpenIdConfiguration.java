package pl.edu.pg.eti.kask.pzw.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.OpenIdAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.ClaimsDefinition;

/**
 * Users log in at the identity provider (authorization code flow). The caller name is taken from the {@code sub} claim
 * and the groups, which are mapped to roles, from the {@code roles} claim. The login is kept in the HTTP session.
 */
@OpenIdAuthenticationMechanismDefinition(
        providerURI = OpenIdConfiguration.PROVIDER,
        clientId = "pzw",
        clientSecret = "secret",
        redirectURI = "${baseURL}/callback",
        redirectToOriginalResource = true,
        scope = {"openid", "profile"},
        claimsDefinition = @ClaimsDefinition(callerNameClaim = "sub", callerGroupsClaim = "roles"))
@ApplicationScoped
public class OpenIdConfiguration {

    public static final String PROVIDER = "http://localhost:9000";

}
