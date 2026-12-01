package br.ufrn.poenalista.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class RegisterForm {

	@NotBlank(message = "Informe o seu nome.")
	@Size(max = 100, message = "O nome deve ter no máximo 100 caracteres.")
	private String name;

	@NotBlank(message = "Informe o seu e-mail.")
	@Email(message = "Informe um e-mail válido.")
	@Size(max = 255, message = "O e-mail deve ter no máximo 255 caracteres.")
	private String email;

	@NotBlank(message = "Informe uma senha.")
	@Size(min = 6, max = 100, message = "A senha deve ter entre 6 e 100 caracteres.")
	private String password;

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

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
