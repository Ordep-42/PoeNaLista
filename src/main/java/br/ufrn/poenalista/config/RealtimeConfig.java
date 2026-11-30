package br.ufrn.poenalista.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.HandlerInterceptor;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

/**
 * Avisa os navegadores conectados sempre que uma ação sobre itens termina com sucesso
 * (história #4). Fica fora dos controllers de item: qualquer nova rota em {@code /itens/**}
 * (adicionar, quantidade, remover, comprado, pendente...) já dispara a atualização.
 */
@Configuration
public class RealtimeConfig implements WebMvcConfigurer {

	/**
	 * Declarado aqui (e não com {@code @Component}) para que testes {@code @WebMvcTest}, que
	 * carregam esta configuração, também tenham o bean sem precisar de mock.
	 */
	@Bean
	public RealtimeUpdates realtimeUpdates() {
		return new RealtimeUpdates();
	}

	@Override
	public void addInterceptors(InterceptorRegistry registry) {
		registry.addInterceptor(new ListChangeInterceptor(realtimeUpdates()))
				.addPathPatterns("/itens", "/itens/**");
	}

	private record ListChangeInterceptor(RealtimeUpdates realtimeUpdates) implements HandlerInterceptor {

		@Override
		public void afterCompletion(HttpServletRequest request, HttpServletResponse response, Object handler,
				Exception ex) {
			// Os services são transacionais e os controllers não: aqui a alteração já foi gravada.
			if ("POST".equals(request.getMethod()) && ex == null && response.getStatus() < 400) {
				realtimeUpdates.notifyListChanged();
			}
		}

	}

}
