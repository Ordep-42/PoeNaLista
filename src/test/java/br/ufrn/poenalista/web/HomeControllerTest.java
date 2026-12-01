package br.ufrn.poenalista.web;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import br.ufrn.poenalista.house.House;
import br.ufrn.poenalista.house.HouseRepository;
import br.ufrn.poenalista.house.ResidentRepository;
import br.ufrn.poenalista.item.CategoryService;
import br.ufrn.poenalista.item.ItemService;
import br.ufrn.poenalista.shoppinglist.DefaultShoppingListService;
import br.ufrn.poenalista.shoppinglist.ShoppingList;
import br.ufrn.poenalista.shoppinglist.ShoppingListRepository;
import br.ufrn.poenalista.user.AuthController;
import br.ufrn.poenalista.user.User;
import br.ufrn.poenalista.user.UserService;

@WebMvcTest(HomeController.class)
class HomeControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockitoBean
	private UserService userService;

	@MockitoBean
	private HouseRepository houseRepository;

	@MockitoBean
	private ResidentRepository residentRepository;

	@MockitoBean
	private ShoppingListRepository shoppingListRepository;

	@MockitoBean
	private ItemService itemService;

	@MockitoBean
	private CategoryService categoryService;

	@MockitoBean
	private DefaultShoppingListService defaultShoppingListService;

	@Test
	void semSessaoRedirecionaParaLogin() throws Exception {
		mockMvc.perform(get("/"))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/login"));
	}

	@Test
	void paginaInicialRenderizaIndexComSessaoECasaAtiva() throws Exception {
		User usuario = new User("Ana", "ana@exemplo.com", "hash");
		House casa = new House("Minha Casa", usuario);
		ShoppingList lista = new ShoppingList(casa, "Lista de Compras");

		given(userService.findById(1L)).willReturn(Optional.of(usuario));
		given(houseRepository.findHousesByUserId(1L)).willReturn(List.of(casa));
		given(residentRepository.existsByHouseIdAndUserId(any(), eq(1L))).willReturn(true);
		given(shoppingListRepository.findByHouseIdAndName(any(), eq("Lista de Compras")))
				.willReturn(Optional.of(lista));
		given(itemService.listItems(anyLong())).willReturn(List.of());
		given(categoryService.listAll()).willReturn(List.of());

		mockMvc.perform(get("/")
				.sessionAttr(AuthController.SESSION_USER_ID, 1L)
				.sessionAttr(AuthController.SESSION_ACTIVE_HOUSE_ID, 1L))
				.andExpect(status().isOk())
				.andExpect(view().name("index"))
				.andExpect(model().attributeExists("lista", "itens", "categorias", "itemForm"));
	}

}
