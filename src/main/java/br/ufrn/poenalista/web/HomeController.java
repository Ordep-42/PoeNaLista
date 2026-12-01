package br.ufrn.poenalista.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import br.ufrn.poenalista.house.House;
import br.ufrn.poenalista.house.HouseRepository;
import br.ufrn.poenalista.house.ResidentRepository;
import br.ufrn.poenalista.item.CategoryService;
import br.ufrn.poenalista.item.ItemForm;
import br.ufrn.poenalista.item.ItemService;
import br.ufrn.poenalista.shoppinglist.DefaultShoppingListService;
import br.ufrn.poenalista.shoppinglist.ShoppingList;
import br.ufrn.poenalista.shoppinglist.ShoppingListContext;
import br.ufrn.poenalista.shoppinglist.ShoppingListRepository;
import br.ufrn.poenalista.user.AuthController;
import br.ufrn.poenalista.user.User;
import br.ufrn.poenalista.user.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
public class HomeController {

	private static final String DEFAULT_LIST_NAME = "Lista de Compras";

	private final UserService userService;
	private final HouseRepository houseRepository;
	private final ResidentRepository residentRepository;
	private final ShoppingListRepository shoppingListRepository;
	private final DefaultShoppingListService defaultShoppingListService;
	private final ItemService itemService;
	private final CategoryService categoryService;

	public HomeController(UserService userService, HouseRepository houseRepository,
			ResidentRepository residentRepository, ShoppingListRepository shoppingListRepository,
			DefaultShoppingListService defaultShoppingListService, ItemService itemService,
			CategoryService categoryService) {
		this.userService = userService;
		this.houseRepository = houseRepository;
		this.residentRepository = residentRepository;
		this.shoppingListRepository = shoppingListRepository;
		this.defaultShoppingListService = defaultShoppingListService;
		this.itemService = itemService;
		this.categoryService = categoryService;
	}

	/** Exibe a lista de compras da casa ativa do usuário autenticado. */
	@GetMapping("/")
	public String home(HttpSession session, Model model) {
		Object userIdAttr = session.getAttribute(AuthController.SESSION_USER_ID);
		if (!(userIdAttr instanceof Long userId)) {
			return "redirect:/login";
		}

		User usuarioLogado = userService.findById(userId).orElse(null);
		if (usuarioLogado == null) {
			session.invalidate();
			return "redirect:/login";
		}

		List<House> casasDoUsuario = houseRepository.findHousesByUserId(userId);
		if (casasDoUsuario.isEmpty()) {
			session.removeAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID);
			return "redirect:/casas";
		}

		House casaAtiva = resolverCasaAtiva(session, userId, casasDoUsuario);
		ShoppingListContext context = resolverContextoDaLista(casaAtiva, userId);

		model.addAttribute("usuarioLogado", usuarioLogado);
		model.addAttribute("casasDoUsuario", casasDoUsuario);
		model.addAttribute("lista", context);
		model.addAttribute("itens", itemService.listItems(context.shoppingListId()));
		model.addAttribute("categorias", categoryService.listAll());

		// Após um POST inválido, o formulário (e o BindingResult) chega via flash attributes.
		if (!model.containsAttribute("itemForm")) {
			model.addAttribute("itemForm", new ItemForm());
		}

		return "index";
	}

	private House resolverCasaAtiva(HttpSession session, Long userId, List<House> casasDoUsuario) {
		Object activeHouseAttr = session.getAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID);
		if (activeHouseAttr instanceof Long activeHouseId) {
			boolean pertenceACasa = residentRepository.existsByHouseIdAndUserId(activeHouseId, userId);
			if (pertenceACasa) {
				for (House house : casasDoUsuario) {
					if (activeHouseId.equals(house.getId())) {
						return house;
					}
				}
			}
		}
		House primeiraCasa = casasDoUsuario.get(0);
		session.setAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID, primeiraCasa.getId());
		return primeiraCasa;
	}

	private ShoppingListContext resolverContextoDaLista(House casaAtiva, Long userId) {
		return shoppingListRepository.findByHouseIdAndName(casaAtiva.getId(), DEFAULT_LIST_NAME)
				.map(list -> new ShoppingListContext(
						list.getId(), list.getName(), casaAtiva.getName(), userId))
				.orElseGet(() -> {
					ShoppingList created = shoppingListRepository.save(
							new ShoppingList(casaAtiva, DEFAULT_LIST_NAME));
					return new ShoppingListContext(
							created.getId(), created.getName(), casaAtiva.getName(), userId);
				});
	}

}
