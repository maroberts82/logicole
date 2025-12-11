package logicole.common.general.security.token;

import io.jsonwebtoken.*;

import javax.enterprise.context.ApplicationScoped;
import javax.enterprise.inject.Produces;

@ApplicationScoped
public class JwtProvider {

    @Produces
    public JwtBuilder provideBuilder() {
        return Jwts.builder();
    }

    @Produces
    public JwtParser provideParser() {
        return Jwts.parser();
    }
}
