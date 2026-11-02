package com.gamesup.security;

import com.gamesup.user.User;
import java.time.Clock;
import java.time.Instant;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * JWT signé HS256 : sujet = identifiant utilisateur, claim « roles » = rôle applicatif.
 * Le serveur ne stocke aucune session (API stateless consommée par le front Angular).
 */
@Service
@RequiredArgsConstructor
public class JwtTokenService implements TokenService {

	static final String ROLES_CLAIM = "roles";

	private final JwtEncoder jwtEncoder;
	private final SecurityProperties properties;
	private final Clock clock;

	@Override
	public IssuedToken issue(User user) {
		Instant now = clock.instant();
		Instant expiresAt = now.plus(properties.jwt().expiration());
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(properties.jwt().issuer())
				.issuedAt(now)
				.expiresAt(expiresAt)
				.subject(String.valueOf(user.getId()))
				.claim("email", user.getEmail())
				.claim(ROLES_CLAIM, List.of(user.getRole().name()))
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
		return new IssuedToken(token, properties.jwt().expiration().toSeconds());
	}
}
