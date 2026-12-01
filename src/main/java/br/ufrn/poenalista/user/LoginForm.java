package br.ufrn.poenalista.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class LoginForm {

	@NotBlank(message = "Informe o seu e-mail.")
	@Email(message = "Informe um e-mail válido.")
	private String email;

	@NotBlank(message = "Informe a sua senha.")
	private String password;

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

}
