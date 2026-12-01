package br.ufrn.poenalista.item;

import org.springframework.stereotype.Controller;
import org.springframework.validation.BindingResult;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.poenalista.house.House;
import br.ufrn.poenalista.house.HouseRepository;
import br.ufrn.poenalista.shoppinglist.DefaultShoppingListService;
import br.ufrn.poenalista.shoppinglist.ShoppingList;
import br.ufrn.poenalista.shoppinglist.ShoppingListContext;
import br.ufrn.poenalista.shoppinglist.ShoppingListRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

/**
 * Ações sobre os itens da lista (história #3). Segue o padrão Post/Redirect/Get: toda ação
 * redireciona para a página inicial, que exibe a lista; mensagens e erros de validação
 * viajam como atributos flash.
 */
@Controller
@RequestMapping("/itens")
public class ItemController {

	static final String FLASH_SUCCESS = "sucesso";
	static final String FLASH_ERROR = "erro";
	static final String SESSION_USER_ID = "LOGGED_USER_ID";
	static final String SESSION_ACTIVE_HOUSE_ID = "ACTIVE_HOUSE_ID";
	private static final String DEFAULT_LIST_NAME = "Lista de Compras";

	private final ItemService itemService;
	private final DefaultShoppingListService defaultShoppingListService;
	private final ShoppingListRepository shoppingListRepository;
	private final HouseRepository houseRepository;

	public ItemController(ItemService itemService,
			DefaultShoppingListService defaultShoppingListService,
			ShoppingListRepository shoppingListRepository,
			HouseRepository houseRepository) {
		this.itemService = itemService;
		this.defaultShoppingListService = defaultShoppingListService;
		this.shoppingListRepository = shoppingListRepository;
		this.houseRepository = houseRepository;
	}

	@PostMapping
	public String add(@Valid @ModelAttribute("itemForm") ItemForm form, BindingResult result,
			HttpSession session, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			redirect.addFlashAttribute("itemForm", form);
			redirect.addFlashAttribute(BindingResult.MODEL_KEY_PREFIX + "itemForm", result);
			redirect.addFlashAttribute(FLASH_ERROR,
					"Não foi possível adicionar o item. Verifique os campos.");
			return "redirect:/";
		}

		ShoppingListContext context = resolveShoppingListContext(session);
		Item item = itemService.addItem(context.shoppingListId(), context.userId(), form.getName(),
				form.getQuantity(), form.getCategoryId());
		redirect.addFlashAttribute(FLASH_SUCCESS, "\"" + item.getName() + "\" adicionado à lista.");
		return "redirect:/";
	}

	@PostMapping("/{id}/quantidade")
	public String updateQuantity(@PathVariable Long id, @Valid @ModelAttribute("quantityForm") QuantityForm form,
			BindingResult result, HttpSession session, RedirectAttributes redirect) {
		if (result.hasErrors()) {
			redirect.addFlashAttribute(FLASH_ERROR, firstErrorMessage(result));
			return "redirect:/";
		}

		ShoppingListContext context = resolveShoppingListContext(session);
		Item item = itemService.updateQuantity(context.shoppingListId(), id, form.getQuantity());
		redirect.addFlashAttribute(FLASH_SUCCESS,
				"Quantidade de \"" + item.getName() + "\" atualizada para " + item.getQuantity() + ".");
		return "redirect:/";
	}

	@PostMapping("/{id}/remover")
	public String remove(@PathVariable Long id, HttpSession session, RedirectAttributes redirect) {
		ShoppingListContext context = resolveShoppingListContext(session);
		itemService.removeItem(context.shoppingListId(), id);
		redirect.addFlashAttribute(FLASH_SUCCESS, "Item removido da lista.");
		return "redirect:/";
	}

	private ShoppingListContext resolveShoppingListContext(HttpSession session) {
		ShoppingListContext fallback = defaultShoppingListService.getOrCreateDefault();
		if (session == null) {
			return fallback;
		}
		Object userIdAttr = session.getAttribute(SESSION_USER_ID);
		Object houseIdAttr = session.getAttribute(SESSION_ACTIVE_HOUSE_ID);
		if (userIdAttr instanceof Long userId && houseIdAttr instanceof Long houseId) {
			ShoppingList list = shoppingListRepository.findByHouseIdAndName(houseId, DEFAULT_LIST_NAME)
					.orElse(null);
			if (list != null) {
				String houseName = houseRepository.findById(houseId)
						.map(House::getName)
						.orElse(fallback.houseName());
				return new ShoppingListContext(list.getId(), list.getName(), houseName, userId);
			}
		}
		return fallback;
	}

	/** Mensagem amigável; erros de conversão (ex.: "abc" na quantidade) não têm mensagem própria. */
	private static String firstErrorMessage(BindingResult result) {
		FieldError error = result.getFieldError();
		if (error == null || error.isBindingFailure()) {
			return "Informe uma quantidade válida (número inteiro maior ou igual a 1).";
		}
		return error.getDefaultMessage();
	}

}
