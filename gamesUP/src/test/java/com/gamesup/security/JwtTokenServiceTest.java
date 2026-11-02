package com.gamesup.security;

import static com.gamesup.support.TestData.user;
import static org.assertj.core.api.Assertions.assertThat;

import com.gamesup.security.TokenService.IssuedToken;
import com.gamesup.user.Role;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import java.util.List;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

class JwtTokenServiceTest {

	private static final String SECRET = Base64.getEncoder().encodeToString("0123456789abcdef0123456789abcdef".getBytes());

	@Test
	void issuedTokenContainsSubjectRolesAndExpiration() {
		SecretKey key = new SecretKeySpec(Base64.getDecoder().decode(SECRET), "HmacSHA256");
		Instant now = Instant.now();
		SecurityProperties properties = new SecurityProperties(
				new SecurityProperties.Jwt(SECRET, Duration.ofMinutes(30), "gamesup-test"),
				new SecurityProperties.Cors(List.of()));
		JwtTokenService service = new JwtTokenService(new NimbusJwtEncoder(new ImmutableSecret<>(key)), properties,
				Clock.fixed(now, ZoneOffset.UTC));

		IssuedToken token = service.issue(user(42, Role.ADMIN));
		Jwt jwt = NimbusJwtDecoder.withSecretKey(key).macAlgorithm(MacAlgorithm.HS256).build().decode(token.value());

		assertThat(token.expiresInSeconds()).isEqualTo(1800);
		assertThat(jwt.getSubject()).isEqualTo("42");
		assertThat(jwt.getClaimAsStringList("roles")).containsExactly("ADMIN");
		assertThat(jwt.getClaimAsString("email")).isEqualTo("user42@test.fr");
		assertThat(jwt.getClaimAsString("iss")).isEqualTo("gamesup-test");
	}
}
