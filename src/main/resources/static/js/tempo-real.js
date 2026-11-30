// Atualização da lista em tempo real (história #4).
// O servidor avisa por Server-Sent Events que a lista mudou; a página busca o HTML atual
// e troca só a seção de itens, sem recarregar a página nem perder o que está no formulário.
(function () {
	'use strict';

	var SECAO_ID = 'secao-itens';
	var pendente = false;
	var buscando = false;

	function secao() {
		return document.getElementById(SECAO_ID);
	}

	// Não atrapalha quem está digitando uma quantidade dentro da lista: espera sair do campo.
	function usuarioEditandoNaLista() {
		var ativo = document.activeElement;
		return ativo && ativo.tagName === 'INPUT' && secao() && secao().contains(ativo);
	}

	function atualizarLista() {
		if (buscando || usuarioEditandoNaLista()) {
			pendente = true;
			return;
		}
		pendente = false;
		buscando = true;
		fetch(window.location.pathname, { headers: { 'Accept': 'text/html' }, cache: 'no-store' })
			.then(function (resposta) { return resposta.ok ? resposta.text() : null; })
			.then(function (html) {
				if (!html) {
					return;
				}
				var nova = new DOMParser().parseFromString(html, 'text/html').getElementById(SECAO_ID);
				var atual = secao();
				if (nova && atual) {
					atual.innerHTML = nova.innerHTML;
				}
			})
			.catch(function () { /* tenta de novo no próximo aviso */ })
			.finally(function () {
				buscando = false;
				if (pendente) {
					atualizarLista();
				}
			});
	}

	if (!window.EventSource || !secao()) {
		return;
	}

	var fonte = new EventSource(secao().getAttribute('data-eventos'));
	fonte.addEventListener('lista-atualizada', atualizarLista);
	// Ao reconectar (queda de rede, servidor reiniciado), pode ter perdido avisos.
	var jaConectou = false;
	fonte.addEventListener('open', function () {
		if (jaConectou) {
			atualizarLista();
		}
		jaConectou = true;
	});

	document.addEventListener('focusout', function () {
		if (pendente) {
			setTimeout(atualizarLista, 0);
		}
	});
})();
