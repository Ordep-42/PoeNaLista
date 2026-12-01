package br.ufrn.poenalista.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.allOf;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import br.ufrn.poenalista.item.Category;
import br.ufrn.poenalista.item.CategoryRepository;
import br.ufrn.poenalista.item.Item;
import br.ufrn.poenalista.item.ItemRepository;
import br.ufrn.poenalista.item.ItemService;
import br.ufrn.poenalista.item.ItemStatus;
import br.ufrn.poenalista.shoppinglist.DefaultShoppingListService;
import br.ufrn.poenalista.shoppinglist.ShoppingList;
import br.ufrn.poenalista.shoppinglist.ShoppingListContext;
import br.ufrn.poenalista.shoppinglist.ShoppingListRepository;
import br.ufrn.poenalista.user.AuthController;
import jakarta.persistence.EntityManager;

/**
 * Testes de aceitação da história #5 — "marcar itens como comprados":
 * <ol>
 * <li>itens exibem uma etiqueta de status (comprado/pendente);</li>
 * <li>é possível marcar itens específicos como comprados (e desfazer);</li>
 * <li>itens recém-adicionados ficam automaticamente pendentes.</li>
 * </ol>
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class MarcarItensCompradosTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ItemRepository itemRepository;

	@Autowired
	private CategoryRepository categoryRepository;

	@Autowired
	private ItemService itemService;

	@Autowired
	private DefaultShoppingListService defaultShoppingListService;

	@Autowired
	private ShoppingListRepository shoppingListRepository;

	@Autowired
	private EntityManager em;

	private ShoppingListContext lista;
	private MockHttpSession sessao;

	@BeforeEach
	void carregaListaPadrao() {
		lista = defaultShoppingListService.getOrCreateDefault();
		ShoppingList shoppingList = shoppingListRepository.findById(lista.shoppingListId()).orElseThrow();
		sessao = new MockHttpSession();
		sessao.setAttribute(AuthController.SESSION_USER_ID, lista.userId());
		sessao.setAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID, shoppingList.getHouse().getId());
	}

	// ---- Critério 3: itens novos são pendentes ----

	@Test
	void itemRecemAdicionadoFicaPendente() throws Exception {
		mockMvc.perform(post("/itens")
				.session(sessao)
				.param("name", "Café")
				.param("quantity", "1")
				.param("categoryId", categoria("Mercearia").getId().toString()))
				.andExpect(status().is3xxRedirection());

		em.flush();
		em.clear();
		Item cafe = itemRepository.findAllWithCategoryByShoppingListId(lista.shoppingListId()).get(0);
		assertThat(cafe.getStatus()).isEqualTo(ItemStatus.PENDING);
		assertThat(cafe.getBoughtBy()).isNull();
		assertThat(cafe.getBoughtAt()).isNull();
	}

	// ---- Critério 1: etiquetas de status ----

	@Test
	void paginaExibeEtiquetaDeStatusDeCadaItem() throws Exception {
		novoItem("Pão");
		Item leite = novoItem("Leite");
		mockMvc.perform(post("/itens/{id}/comprado", leite.getId()).session(sessao));
		em.flush();
		em.clear();

		mockMvc.perform(get("/").session(sessao))
				.andExpect(status().isOk())
				.andExpect(content().string(allOf(
						containsString("etiqueta-pendente"),
						containsString("etiqueta-comprado"),
						containsString("item-comprado"),
						containsString("/itens/" + leite.getId() + "/pendente"))));
	}

	// ---- Critério 2: marcar itens específicos como comprados ----

	@Test
	void marcaItemEspecificoComoComprado() throws Exception {
		Item arroz = novoItem("Arroz");
		Item feijao = novoItem("Feijão");

		mockMvc.perform(post("/itens/{id}/comprado", arroz.getId()).session(sessao))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/"))
				.andExpect(flash().attributeExists("sucesso"));

		em.flush();
		em.clear();
		Item arrozSalvo = itemRepository.findById(arroz.getId()).orElseThrow();
		assertThat(arrozSalvo.getStatus()).isEqualTo(ItemStatus.BOUGHT);
		assertThat(arrozSalvo.getBoughtBy().getId()).isEqualTo(lista.userId());
		assertThat(arrozSalvo.getBoughtAt()).isNotNull();
		assertThat(itemRepository.findById(feijao.getId())).get()
				.extracting(Item::getStatus).isEqualTo(ItemStatus.PENDING);
	}

	@Test
	void marcarDeNovoComoCompradoNaoAlteraQuandoFoiComprado() throws Exception {
		Item arroz = novoItem("Arroz");
		mockMvc.perform(post("/itens/{id}/comprado", arroz.getId()).session(sessao));
		em.flush();
		em.clear();
		var primeiraCompra = itemRepository.findById(arroz.getId()).orElseThrow().getBoughtAt();

		mockMvc.perform(post("/itens/{id}/comprado", arroz.getId()).session(sessao))
				.andExpect(status().is3xxRedirection());

		em.flush();
		em.clear();
		assertThat(itemRepository.findById(arroz.getId()).orElseThrow().getBoughtAt())
				.isEqualTo(primeiraCompra);
	}

	@Test
	void desmarcaItemCompradoVoltandoParaPendente() throws Exception {
		Item arroz = novoItem("Arroz");
		mockMvc.perform(post("/itens/{id}/comprado", arroz.getId()).session(sessao));
		em.flush();
		em.clear();

		mockMvc.perform(post("/itens/{id}/pendente", arroz.getId()).session(sessao))
				.andExpect(status().is3xxRedirection())
				.andExpect(redirectedUrl("/"))
				.andExpect(flash().attributeExists("sucesso"));

		em.flush();
		em.clear();
		Item salvo = itemRepository.findById(arroz.getId()).orElseThrow();
		assertThat(salvo.getStatus()).isEqualTo(ItemStatus.PENDING);
		assertThat(salvo.getBoughtBy()).isNull();
		assertThat(salvo.getBoughtAt()).isNull();
	}

	@Test
	void marcarItemInexistenteRetorna404() throws Exception {
		mockMvc.perform(post("/itens/{id}/comprado", 999999).session(sessao)).andExpect(status().isNotFound());
		mockMvc.perform(post("/itens/{id}/pendente", 999999).session(sessao)).andExpect(status().isNotFound());
	}

	// ---- auxiliares ----

	private Item novoItem(String nome) {
		Item item = itemService.addItem(lista.shoppingListId(), lista.userId(), nome, 1,
				categoria("Outros").getId());
		em.flush();
		return item;
	}

	private Category categoria(String nome) {
		return categoryRepository.findAllByOrderByIdAsc().stream()
				.filter(c -> c.getName().equals(nome))
				.findFirst()
				.orElseThrow();
	}

}
