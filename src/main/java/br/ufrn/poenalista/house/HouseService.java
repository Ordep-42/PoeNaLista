package br.ufrn.poenalista.house;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Locale;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.poenalista.shoppinglist.ShoppingList;
import br.ufrn.poenalista.shoppinglist.ShoppingListRepository;
import br.ufrn.poenalista.user.User;

@Service
public class HouseService {

	private static final String DEFAULT_LIST_NAME = "Lista de Compras";
	private static final String CODE_CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final int CODE_LENGTH = 8;
	private static final Duration INVITE_TTL = Duration.ofDays(7);

	private final HouseRepository houseRepository;
	private final ResidentRepository residentRepository;
	private final InviteRepository inviteRepository;
	private final ShoppingListRepository shoppingListRepository;
	private final SecureRandom random = new SecureRandom();

	public HouseService(HouseRepository houseRepository, ResidentRepository residentRepository,
			InviteRepository inviteRepository, ShoppingListRepository shoppingListRepository) {
		this.houseRepository = houseRepository;
		this.residentRepository = residentRepository;
		this.inviteRepository = inviteRepository;
		this.shoppingListRepository = shoppingListRepository;
	}

	@Transactional(readOnly = true)
	public List<House> listHousesForUser(Long userId) {
		return houseRepository.findHousesByUserId(userId);
	}

	@Transactional(readOnly = true)
	public boolean isResident(Long houseId, Long userId) {
		if (houseId == null || userId == null) {
			return false;
		}
		return residentRepository.existsByHouseIdAndUserId(houseId, userId);
	}

	@Transactional
	public House createHouse(String name, User creator) {
		House house = houseRepository.save(new House(name.trim(), creator));
		residentRepository.save(new Resident(house, creator, ResidentRole.MODERATOR));
		shoppingListRepository.findByHouseIdAndName(house.getId(), DEFAULT_LIST_NAME)
				.orElseGet(() -> shoppingListRepository.save(new ShoppingList(house, DEFAULT_LIST_NAME)));
		return house;
	}

	@Transactional
	public Invite createInvite(Long houseId, User creator) {
		House house = houseRepository.findById(houseId)
				.orElseThrow(() -> new IllegalArgumentException("Casa não encontrada."));
		if (!residentRepository.existsByHouseIdAndUserId(houseId, creator.getId())) {
			throw new IllegalStateException("Usuário não pertence à casa.");
		}
		String code = generateUniqueCode();
		Instant expiresAt = Instant.now().plus(INVITE_TTL);
		return inviteRepository.save(new Invite(house, code, creator, expiresAt));
	}

	@Transactional
	public House joinByInviteCode(String rawCode, User user) {
		String normalizedCode = rawCode == null ? "" : rawCode.trim().toUpperCase(Locale.ROOT);
		Invite invite = inviteRepository.findByCode(normalizedCode)
				.orElseThrow(() -> new IllegalArgumentException("Código de convite inválido."));
		if (!invite.getExpiresAt().isAfter(Instant.now())) {
			throw new IllegalArgumentException("Este código de convite expirou.");
		}
		House house = invite.getHouse();
		if (!residentRepository.existsByHouseIdAndUserId(house.getId(), user.getId())) {
			residentRepository.save(new Resident(house, user, ResidentRole.MEMBER));
		}
		return house;
	}

	private String generateUniqueCode() {
		String candidate;
		do {
			StringBuilder sb = new StringBuilder(CODE_LENGTH);
			for (int i = 0; i < CODE_LENGTH; i++) {
				sb.append(CODE_CHARS.charAt(random.nextInt(CODE_CHARS.length())));
			}
			candidate = sb.toString();
		} while (inviteRepository.findByCode(candidate).isPresent());
		return candidate;
	}

}
