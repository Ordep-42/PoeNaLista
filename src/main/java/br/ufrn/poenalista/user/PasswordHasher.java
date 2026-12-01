package br.ufrn.poenalista.user;

import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

import org.springframework.stereotype.Component;

@Component
public class PasswordHasher {

	private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
	private static final int ITERATIONS = 65_536;
	private static final int KEY_LENGTH = 256;
	private static final int SALT_BYTES = 16;

	private final SecureRandom secureRandom = new SecureRandom();

	public String hash(String rawPassword) {
		byte[] salt = new byte[SALT_BYTES];
		secureRandom.nextBytes(salt);
		byte[] derived = pbkdf2(rawPassword.toCharArray(), salt, ITERATIONS, KEY_LENGTH);
		return ITERATIONS + ":"
				+ Base64.getEncoder().encodeToString(salt) + ":"
				+ Base64.getEncoder().encodeToString(derived);
	}

	public boolean matches(String rawPassword, String storedHash) {
		if (rawPassword == null || storedHash == null) {
			return false;
		}
		String[] parts = storedHash.split(":");
		if (parts.length != 3) {
			return false;
		}
		int iterations;
		try {
			iterations = Integer.parseInt(parts[0]);
		} catch (NumberFormatException ex) {
			return false;
		}
		byte[] salt = Base64.getDecoder().decode(parts[1]);
		byte[] expected = Base64.getDecoder().decode(parts[2]);
		byte[] actual = pbkdf2(rawPassword.toCharArray(), salt, iterations, expected.length * 8);
		return MessageDigest.isEqual(expected, actual);
	}

	private byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyLength) {
		try {
			PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyLength);
			SecretKeyFactory factory = SecretKeyFactory.getInstance(ALGORITHM);
			return factory.generateSecret(spec).getEncoded();
		} catch (GeneralSecurityException ex) {
			throw new IllegalStateException("Erro ao processar hash de senha", ex);
		} catch (RuntimeException ex) {
			throw ex;
		} finally {
			java.util.Arrays.fill(password, '\0');
		}
	}

}
