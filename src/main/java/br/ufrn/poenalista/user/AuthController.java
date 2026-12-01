package br.ufrn.poenalista.user;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;

@Controller
public class AuthController {

	public static final String SESSION_USER_ID = "LOGGED_USER_ID";
	public static final String SESSION_ACTIVE_HOUSE_ID = "ACTIVE_HOUSE_ID";

	private final UserService userService;

	public AuthController(UserService userService) {
		this.userService = userService;
	}

	@GetMapping("/login")
	public String loginPage(HttpSession session, Model model) {
		if (session.getAttribute(SESSION_USER_ID) != null) {
			return "redirect:/";
		}
		if (!model.containsAttribute("loginForm")) {
			model.addAttribute("loginForm", new LoginForm());
		}
		return "user/login";
	}

	@PostMapping("/login")
	public String login(@Valid @ModelAttribute("loginForm") LoginForm loginForm,
			BindingResult bindingResult,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("loginForm", loginForm);
			redirectAttributes.addFlashAttribute(
					"org.springframework.validation.BindingResult.loginForm", bindingResult);
			return "redirect:/login";
		}
		try {
			User user = userService.authenticate(loginForm.getEmail(), loginForm.getPassword());
			session.setAttribute(SESSION_USER_ID, user.getId());
			session.removeAttribute(SESSION_ACTIVE_HOUSE_ID);
			return "redirect:/";
		} catch (InvalidCredentialsException ex) {
			redirectAttributes.addFlashAttribute("loginForm", loginForm);
			redirectAttributes.addFlashAttribute("erroAuth", ex.getMessage());
			return "redirect:/login";
		}
	}

	@GetMapping("/cadastro")
	public String registerPage(HttpSession session, Model model) {
		if (session.getAttribute(SESSION_USER_ID) != null) {
			return "redirect:/";
		}
		if (!model.containsAttribute("registerForm")) {
			model.addAttribute("registerForm", new RegisterForm());
		}
		return "user/cadastro";
	}

	@PostMapping("/cadastro")
	public String register(@Valid @ModelAttribute("registerForm") RegisterForm registerForm,
			BindingResult bindingResult,
			HttpSession session,
			RedirectAttributes redirectAttributes) {
		if (bindingResult.hasErrors()) {
			redirectAttributes.addFlashAttribute("registerForm", registerForm);
			redirectAttributes.addFlashAttribute(
					"org.springframework.validation.BindingResult.registerForm", bindingResult);
			return "redirect:/cadastro";
		}
		try {
			User created = userService.register(
					registerForm.getName(), registerForm.getEmail(), registerForm.getPassword());
			session.setAttribute(SESSION_USER_ID, created.getId());
			session.removeAttribute(SESSION_ACTIVE_HOUSE_ID);
			return "redirect:/";
		} catch (EmailAlreadyExistsException ex) {
			redirectAttributes.addFlashAttribute("registerForm", registerForm);
			redirectAttributes.addFlashAttribute("erroAuth", ex.getMessage());
			return "redirect:/cadastro";
		}
	}

	@PostMapping("/logout")
	public String logout(HttpSession session) {
		session.invalidate();
		return "redirect:/login";
	}

}
