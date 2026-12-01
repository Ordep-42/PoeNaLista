package br.ufrn.poenalista.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.UncheckedIOException;
import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;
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

import br.ufrn.poenalista.config.RealtimeUpdates;
import br.ufrn.poenalista.item.CategoryRepository;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ListaEmTempoRealHttpTest {

	private static final String EVENTO = "event:" + RealtimeUpdates.LIST_CHANGED_EVENT;
	private static final Pattern ID_DO_ITEM = Pattern.compile(
			"id=\"item-(\\d+)\"[\\s\\S]*?<span class=\"item-nome\">\\s*Item tempo real\\s*</span>");

	@Value("${local.server.port}")
	private int port;

	@Autowired
	private CategoryRepository categoryRepository;

	private final HttpClient http = HttpClient.newBuilder()
			.cookieHandler(new CookieManager())
			.followRedirects(HttpClient.Redirect.NEVER)
			.build();

	private final BlockingQueue<String> linhasRecebidas = new LinkedBlockingQueue<>();
	private CompletableFuture<HttpResponse<Stream<String>>> conexao;
	private Thread leitor;
	private volatile boolean fechandoConexao;

	@BeforeEach
	void outroMoradorAbreAPagina() throws Exception {
		fechandoConexao = false;
		autenticarComCasaAtiva();

		conexao = http.sendAsync(HttpRequest.newBuilder(uri("/eventos/lista"))
				.header("Accept", "text/event-stream").GET().build(),
				HttpResponse.BodyHandlers.ofLines());
		HttpResponse<Stream<String>> resposta = conexao.get(5, TimeUnit.SECONDS);
		assertThat(resposta.statusCode()).isEqualTo(200);
		assertThat(resposta.headers().firstValue("Content-Type"))
				.get().asString().startsWith("text/event-stream");

		leitor = new Thread(() -> {
			try {
				resposta.body().forEach(linhasRecebidas::add);
			} catch (UncheckedIOException ex) {
				if (!fechandoConexao) {
					throw ex;
				}
			}
		});
		leitor.setDaemon(true);
		leitor.start();
	}

	@AfterEach
	void fechaConexao() {
		fechandoConexao = true;
		if (conexao != null) {
			conexao.thenAccept(r -> {
				try {
					r.body().close();
				} catch (Exception ignored) {
				}
			});
		}
		if (leitor != null) {
			leitor.interrupt();
		}
	}

	@Test
	void alteracoesNaListaSaoAvisadasAosDemaisMoradores() throws Exception {
		post("/itens", "name=Item+tempo+real&quantity=1&categoryId=" + categoriaQualquer());
		esperaAviso();

		String id = idDoItemNaPagina();
		try {
			post("/itens/" + id + "/comprado", "");
			esperaAviso();

			post("/itens/" + id + "/pendente", "");
			esperaAviso();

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

	private void autenticarComCasaAtiva() throws Exception {
		String email = "sse-" + UUID.randomUUID() + "@exemplo.com";
		String formCadastro = "name=Teste+SSE&email="
				+ URLEncoder.encode(email, StandardCharsets.UTF_8)
				+ "&password=senha123";
		http.send(HttpRequest.newBuilder(uri("/cadastro"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(formCadastro))
				.build(), HttpResponse.BodyHandlers.ofString());

		http.send(HttpRequest.newBuilder(uri("/casas"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString("name=Casa+SSE"))
				.build(), HttpResponse.BodyHandlers.ofString());
	}

	private void esperaAviso() throws InterruptedException {
		assertThat(proximoEvento(5000)).as("aviso de lista atualizada").isEqualTo(EVENTO);
	}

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
