package br.ufrn.poenalista.config;

import java.io.IOException;
import java.time.Duration;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import org.springframework.context.event.ContextClosedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/**
 * Mantém as conexões Server-Sent Events abertas pelos navegadores e avisa todas elas quando a
 * lista muda (história #4). O aviso não carrega dados: cada navegador busca de novo a própria
 * lista, então a mesma notificação serve para qualquer casa/usuário.
 *
 * <p>O bean é declarado em {@link RealtimeConfig}.
 */
public class RealtimeUpdates {

	/** Nome do evento SSE escutado por {@code static/js/tempo-real.js}. */
	public static final String LIST_CHANGED_EVENT = "lista-atualizada";

	/** Ao expirar, o navegador (EventSource) reconecta sozinho. */
	private static final Duration TIMEOUT = Duration.ofMinutes(30);

	private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

	public SseEmitter subscribe() {
		SseEmitter emitter = new SseEmitter(TIMEOUT.toMillis());
		emitters.add(emitter);
		emitter.onCompletion(() -> emitters.remove(emitter));
		emitter.onTimeout(() -> emitters.remove(emitter));
		emitter.onError(e -> emitters.remove(emitter));
		try {
			// Comentário inicial: envia os cabeçalhos já, confirmando a conexão ao navegador.
			emitter.send(SseEmitter.event().comment("conectado"));
		} catch (IOException e) {
			emitters.remove(emitter);
		}
		return emitter;
	}

	public void notifyListChanged() {
		for (SseEmitter emitter : emitters) {
			try {
				emitter.send(SseEmitter.event()
						.name(LIST_CHANGED_EVENT)
						.data(System.currentTimeMillis()));
			} catch (IOException | IllegalStateException e) {
				// Navegador fechou a aba/conexão.
				emitters.remove(emitter);
			}
		}
	}

	/** Fecha as conexões antes do desligamento gracioso, para ele não esperar o timeout. */
	@EventListener(ContextClosedEvent.class)
	public void closeAll() {
		emitters.forEach(SseEmitter::complete);
		emitters.clear();
	}

}
