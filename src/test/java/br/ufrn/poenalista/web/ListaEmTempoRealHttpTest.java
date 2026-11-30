package br.ufrn.poenalista.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

import br.ufrn.poenalista.item.CategoryRepository;
import br.ufrn.poenalista.config.RealtimeUpdates;

/**
 * Testes de aceitação da história #4 — "ver a lista se atualizar em tempo real":
 * <ol>
 * <li>um item adicionado por um morador é avisado aos demais sem recarregar a página;</li>
 * <li>marcar/desmarcar um item é avisado aos demais em tempo real.</li>
 * </ol>
 * Usa HTTP real (Tomcat embutido): um cliente fica escutando {@code /eventos/lista} (como o
 * EventSource do navegador) enquanto outro faz as alterações. Não roda em transação, então o
 * item criado é removido ao final do próprio teste.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ListaEmTempoRealHttpTest {

	private static final String EVENTO = "event:" + RealtimeUpdates.LIST_CHANGED_EVENT;
	private static final Pattern ID_DO_ITEM = Pattern.compile(
			"id=\"item-(\\d+)\"[^>]*>\\s*<div class=\"item-info\">\\s*"
					+ "<span class=\"item-nome\">Item tempo real</span>");

	@Value("${local.server.port}")
	private int port;

	@Autowired
	private CategoryRepository categoryRepository;

	private final HttpClient http = HttpClient.newBuilder().followRedirects(HttpClient.Redirect.NEVER).build();

	private final BlockingQueue<String> linhasRecebidas = new LinkedBlockingQueue<>();
	private CompletableFuture<HttpResponse<Stream<String>>> conexao;
	private Thread leitor;

	@BeforeEach
	void outroMoradorAbreAPagina() throws Exception {
		conexao = http.sendAsync(HttpRequest.newBuilder(uri("/eventos/lista"))
				.header("Accept", "text/event-stream").GET().build(),
				HttpResponse.BodyHandlers.ofLines());
		HttpResponse<Stream<String>> resposta = conexao.get(5, TimeUnit.SECONDS);
		assertThat(resposta.statusCode()).isEqualTo(200);
		assertThat(resposta.headers().firstValue("Content-Type"))
				.get().asString().startsWith("text/event-stream");

		leitor = new Thread(() -> resposta.body().forEach(linhasRecebidas::add));
		leitor.setDaemon(true);
		leitor.start();
	}

	@AfterEach
	void fechaConexao() {
		conexao.thenAccept(r -> r.body().close());
		leitor.interrupt();
	}

	@Test
	void alteracoesNaListaSaoAvisadasAosDemaisMoradores() throws Exception {
		// Critério 1: item adicionado
		post("/itens", "name=Item+tempo+real&quantity=1&categoryId=" + categoriaQualquer());
		esperaAviso();

		String id = idDoItemNaPagina();
		try {
			// Critério 2: marcar e desmarcar
			post("/itens/" + id + "/comprado", "");
			esperaAviso();

			post("/itens/" + id + "/pendente", "");
			esperaAviso();

			// Demais alterações da lista também são avisadas
			post("/itens/" + id + "/quantidade", "quantity=3");
			esperaAviso();
		} finally {
			post("/itens/" + id + "/remover", "");
		}
		esperaAviso();
	}

	@Test
	void acaoQueFalhaNaoGeraAviso() throws Exception {
		HttpResponse<String> resposta = post("/itens/999999/comprado", "");

		assertThat(resposta.statusCode()).isEqualTo(404);
		assertThat(proximoEvento(500)).isNull();
	}

	@Test
	void paginaCarregaOScriptDeTempoReal() throws Exception {
		String pagina = http.send(HttpRequest.newBuilder(uri("/")).GET().build(),
				HttpResponse.BodyHandlers.ofString()).body();

		assertThat(pagina)
				.contains("id=\"secao-itens\"")
				.contains("data-eventos=\"/eventos/lista\"")
				.contains("/js/tempo-real.js");
		assertThat(http.send(HttpRequest.newBuilder(uri("/js/tempo-real.js")).GET().build(),
				HttpResponse.BodyHandlers.ofString()).statusCode()).isEqualTo(200);
	}

	// ---- auxiliares ----

	private void esperaAviso() throws InterruptedException {
		assertThat(proximoEvento(5000)).as("aviso de lista atualizada").isEqualTo(EVENTO);
	}

	/** Próxima linha "event:..." recebida, ou {@code null} se nada chegar no prazo. */
	private String proximoEvento(long timeoutMs) throws InterruptedException {
		long limite = System.currentTimeMillis() + timeoutMs;
		while (true) {
			long resta = limite - System.currentTimeMillis();
			String linha = resta > 0 ? linhasRecebidas.poll(resta, TimeUnit.MILLISECONDS) : null;
			if (linha == null || linha.startsWith("event:")) {
				return linha;
			}
		}
	}

	private HttpResponse<String> post(String caminho, String corpo) throws Exception {
		return http.send(HttpRequest.newBuilder(uri(caminho))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(corpo))
				.build(), HttpResponse.BodyHandlers.ofString());
	}

	private String idDoItemNaPagina() throws Exception {
		String pagina = http.send(HttpRequest.newBuilder(uri("/")).GET().build(),
				HttpResponse.BodyHandlers.ofString()).body();
		Matcher m = ID_DO_ITEM.matcher(pagina);
		assertThat(m.find()).as("item criado aparece na página").isTrue();
		return m.group(1);
	}

	private Long categoriaQualquer() {
		return categoryRepository.findAllByOrderByIdAsc().get(0).getId();
	}

	private URI uri(String path) {
		return URI.create("http://localhost:" + port + path);
	}

}
