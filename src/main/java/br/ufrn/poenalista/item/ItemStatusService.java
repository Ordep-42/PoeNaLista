package br.ufrn.poenalista.item;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.poenalista.user.UserRepository;

/** Casos de uso da história #5: marcar itens da lista como comprados ou pendentes. */
@Service
public class ItemStatusService {

	private final ItemRepository itemRepository;
	private final UserRepository userRepository;

	public ItemStatusService(ItemRepository itemRepository, UserRepository userRepository) {
		this.itemRepository = itemRepository;
		this.userRepository = userRepository;
	}

	@Transactional
	public Item markAsBought(Long shoppingListId, Long itemId, Long boughtByUserId) {
		Item item = findInList(shoppingListId, itemId);
		item.markAsBought(userRepository.getReferenceById(boughtByUserId));
		return item;
	}

	@Transactional
	public Item markAsPending(Long shoppingListId, Long itemId) {
		Item item = findInList(shoppingListId, itemId);
		item.markAsPending();
		return item;
	}

	private Item findInList(Long shoppingListId, Long itemId) {
		return itemRepository.findByIdAndShoppingListId(itemId, shoppingListId)
				.orElseThrow(() -> new ItemNotFoundException(itemId));
	}

}
