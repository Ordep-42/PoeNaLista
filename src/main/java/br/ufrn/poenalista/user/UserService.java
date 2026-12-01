package br.ufrn.poenalista.user;

import java.util.Locale;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserService {

	private final UserRepository userRepository;
	private final PasswordHasher passwordHasher;

	public UserService(UserRepository userRepository, PasswordHasher passwordHasher) {
		this.userRepository = userRepository;
		this.passwordHasher = passwordHasher;
	}

	@Transactional
	public User register(String name, String email, String rawPassword) {
		String normalizedEmail = normalizeEmail(email);
		if (userRepository.findByEmail(normalizedEmail).isPresent()) {
			throw new EmailAlreadyExistsException(normalizedEmail);
		}
		String passwordHash = passwordHasher.hash(rawPassword);
		User user = new User(name.trim(), normalizedEmail, passwordHash);
		return userRepository.save(user);
	}

	@Transactional(readOnly = true)
	public User authenticate(String email, String rawPassword) {
		String normalizedEmail = normalizeEmail(email);
		User user = userRepository.findByEmail(normalizedEmail)
				.orElseThrow(InvalidCredentialsException::new);
		if (!passwordHasher.matches(rawPassword, user.getPasswordHash())) {
			throw new InvalidCredentialsException();
		}
		return user;
	}

	@Transactional(readOnly = true)
	public Optional<User> findById(Long userId) {
		if (userId == null) {
			return Optional.empty();
		}
		return userRepository.findById(userId);
	}

	private String normalizeEmail(String email) {
		return email == null ? "" : email.trim().toLowerCase(Locale.ROOT);
	}

}
