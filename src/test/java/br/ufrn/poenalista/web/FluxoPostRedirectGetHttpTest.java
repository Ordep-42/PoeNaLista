package br.ufrn.poenalista.web;

import static org.assertj.core.api.Assertions.assertThat;

import java.net.CookieManager;
import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;

/**
 * Exercita o fluxo Post/Redirect/Get sobre HTTP real (Tomcat embutido), o que o MockMvc não
 * cobre: o redirect não pode levar {@code ;jsessionid=...} na URL — senão {@code GET /} não
 * casa com o {@code HomeController} e a página quebra.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class FluxoPostRedirectGetHttpTest {

	@Value("${local.server.port}")
	private int port;

	private final HttpClient http = HttpClient.newBuilder()
			.cookieHandler(new CookieManager())
			.followRedirects(HttpClient.Redirect.NEVER)
			.build();

	@Test
	void redirectAposPostNaoExpoeSessaoNaUrlEExibeMensagemFlash() throws Exception {
		autenticarComCasaAtiva();

		HttpResponse<String> post = http.send(HttpRequest.newBuilder(uri("/itens"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString("name=&quantity=0&categoryId="))
				.build(), HttpResponse.BodyHandlers.ofString());

		assertThat(post.statusCode()).isEqualTo(302);
		String location = post.headers().firstValue("Location").orElseThrow();
		assertThat(location).doesNotContainIgnoringCase("jsessionid");

		URI redirectUri = URI.create(location).isAbsolute() ? URI.create(location) : uri(location);
		HttpResponse<String> get = http.send(HttpRequest.newBuilder(redirectUri)
				.GET()
				.build(), HttpResponse.BodyHandlers.ofString());

		assertThat(get.statusCode()).isEqualTo(200);
		assertThat(get.body())
				.contains("Lista de Compras")
				.contains("Não foi possível adicionar o item")
				.contains("Informe o nome do item.");
	}

	private void autenticarComCasaAtiva() throws Exception {
		String email = "prg-" + UUID.randomUUID() + "@exemplo.com";
		String formCadastro = "name=Teste+PRG&email="
				+ URLEncoder.encode(email, StandardCharsets.UTF_8)
				+ "&password=senha123";

		HttpResponse<String> cadastro = http.send(HttpRequest.newBuilder(uri("/cadastro"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString(formCadastro))
				.build(), HttpResponse.BodyHandlers.ofString());
		assertThat(cadastro.statusCode()).isEqualTo(302);

		HttpResponse<String> casa = http.send(HttpRequest.newBuilder(uri("/casas"))
				.header("Content-Type", "application/x-www-form-urlencoded")
				.POST(HttpRequest.BodyPublishers.ofString("name=Casa+PRG"))
				.build(), HttpResponse.BodyHandlers.ofString());
		assertThat(casa.statusCode()).isEqualTo(302);
	}

	private URI uri(String path) {
		return URI.create("http://localhost:" + port + path);
	}

}
