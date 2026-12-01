package br.ufrn.poenalista.item;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.poenalista.config.RealtimeUpdates;
import br.ufrn.poenalista.shoppinglist.DefaultShoppingListService;
import br.ufrn.poenalista.shoppinglist.ShoppingListContext;

/**
 * Marcação de itens como comprado/pendente (história #5). Segue o mesmo padrão
 * Post/Redirect/Get de {@link ItemController}.
 */
@Controller
@RequestMapping("/itens/{id}")
public class ItemStatusController {

	private final ItemStatusService itemStatusService;
	private final DefaultShoppingListService defaultShoppingListService;
	private final RealtimeUpdates realtimeUpdates;

	public ItemStatusController(ItemStatusService itemStatusService,
			DefaultShoppingListService defaultShoppingListService,
			RealtimeUpdates realtimeUpdates) {
		this.itemStatusService = itemStatusService;
		this.defaultShoppingListService = defaultShoppingListService;
		this.realtimeUpdates = realtimeUpdates;
	}

	@PostMapping("/comprado")
	public String markAsBought(@PathVariable Long id, RedirectAttributes redirect) {
		ShoppingListContext context = defaultShoppingListService.getOrCreateDefault();
		Item item = itemStatusService.markAsBought(context.shoppingListId(), id, context.userId());
		realtimeUpdates.notifyListChanged();
		redirect.addFlashAttribute(ItemController.FLASH_SUCCESS,
				"\"" + item.getName() + "\" marcado como comprado.");
		return "redirect:/";
	}

	@PostMapping("/pendente")
	public String markAsPending(@PathVariable Long id, RedirectAttributes redirect) {
		ShoppingListContext context = defaultShoppingListService.getOrCreateDefault();
		Item item = itemStatusService.markAsPending(context.shoppingListId(), id);
		realtimeUpdates.notifyListChanged();
		redirect.addFlashAttribute(ItemController.FLASH_SUCCESS,
				"\"" + item.getName() + "\" voltou para pendente.");
		return "redirect:/";
	}

}
