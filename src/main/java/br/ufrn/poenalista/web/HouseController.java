package br.ufrn.poenalista.web;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.ufrn.poenalista.house.House;
import br.ufrn.poenalista.house.HouseService;
import br.ufrn.poenalista.house.Invite;
import br.ufrn.poenalista.user.AuthController;
import br.ufrn.poenalista.user.User;
import br.ufrn.poenalista.user.UserService;
import jakarta.servlet.http.HttpSession;

@Controller
public class HouseController {

	private final UserService userService;
	private final HouseService houseService;

	public HouseController(UserService userService, HouseService houseService) {
		this.userService = userService;
		this.houseService = houseService;
	}

	@GetMapping("/casas")
	public String housesPage(HttpSession session, Model model) {
		User usuarioLogado = requireUser(session);
		if (usuarioLogado == null) {
			return "redirect:/login";
		}

		List<House> casas = houseService.listHousesForUser(usuarioLogado.getId());
		Long ativaId = (Long) session.getAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID);

		model.addAttribute("usuarioLogado", usuarioLogado);
		model.addAttribute("casas", casas);
		model.addAttribute("casaAtivaId", ativaId);
		return "house/casas";
	}

	@PostMapping("/casas")
	public String createHouse(@RequestParam("name") String name,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		User usuarioLogado = requireUser(session);
		if (usuarioLogado == null) {
			return "redirect:/login";
		}
		if (name == null || name.isBlank()) {
			redirectAttributes.addFlashAttribute("erro", "Informe um nome para a casa.");
			return "redirect:/casas";
		}

		House created = houseService.createHouse(name, usuarioLogado);
		session.setAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID, created.getId());
		redirectAttributes.addFlashAttribute("sucesso", "Casa criada com sucesso.");
		return "redirect:/";
	}

	@PostMapping("/casas/entrar")
	public String joinHouse(@RequestParam("code") String code,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		User usuarioLogado = requireUser(session);
		if (usuarioLogado == null) {
			return "redirect:/login";
		}
		try {
			House joined = houseService.joinByInviteCode(code, usuarioLogado);
			session.setAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID, joined.getId());
			redirectAttributes.addFlashAttribute("sucesso", "Você entrou na casa " + joined.getName() + ".");
			return "redirect:/";
		} catch (IllegalArgumentException ex) {
			redirectAttributes.addFlashAttribute("erro", ex.getMessage());
			return "redirect:/casas";
		}
	}

	@PostMapping("/casas/selecionar")
	public String selectHouse(@RequestParam("houseId") Long houseId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		User usuarioLogado = requireUser(session);
		if (usuarioLogado == null) {
			return "redirect:/login";
		}
		if (!houseService.isResident(houseId, usuarioLogado.getId())) {
			redirectAttributes.addFlashAttribute("erro", "Você não participa dessa casa.");
			return "redirect:/casas";
		}
		session.setAttribute(AuthController.SESSION_ACTIVE_HOUSE_ID, houseId);
		return "redirect:/";
	}

	@PostMapping("/casas/{houseId}/convites")
	public String createInvite(@PathVariable("houseId") Long houseId,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		User usuarioLogado = requireUser(session);
		if (usuarioLogado == null) {
			return "redirect:/login";
		}
		try {
			Invite invite = houseService.createInvite(houseId, usuarioLogado);
			redirectAttributes.addFlashAttribute("codigoConvite", invite.getCode());
			redirectAttributes.addFlashAttribute("sucesso", "Convite gerado: " + invite.getCode());
		} catch (RuntimeException ex) {
			redirectAttributes.addFlashAttribute("erro", ex.getMessage());
		}
		return "redirect:/casas";
	}

	private User requireUser(HttpSession session) {
		Object idAttr = session.getAttribute(AuthController.SESSION_USER_ID);
		if (!(idAttr instanceof Long userId)) {
			return null;
		}
		User user = userService.findById(userId).orElse(null);
		if (user == null) {
			session.invalidate();
		}
		return user;
	}

}
