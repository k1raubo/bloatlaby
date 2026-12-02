package pl.edu.pg.eti.kask.pzw.security;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.security.enterprise.authentication.mechanism.http.OpenIdAuthenticationMechanismDefinition;
import jakarta.security.enterprise.authentication.mechanism.http.openid.ClaimsDefinition;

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
