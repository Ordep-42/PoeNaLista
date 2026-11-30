package br.ufrn.poenalista.config;

import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Canal de eventos em tempo real da lista (história #4). */
@RestController
public class RealtimeController {

	private final RealtimeUpdates realtimeUpdates;

	public RealtimeController(RealtimeUpdates realtimeUpdates) {
		this.realtimeUpdates = realtimeUpdates;
	}

	@GetMapping(path = "/eventos/lista", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
	public SseEmitter subscribe() {
		return realtimeUpdates.subscribe();
	}

}
