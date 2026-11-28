package ua.kneu.creditconclusion.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;

/** Дані форми реєстрації. Обмеження 72 символи: BCrypt враховує лише перші 72 байти пароля. */
@Data
public class RegistrationForm {

    @NotBlank(message = "Вкажіть логін")
    @Size(min = 3, max = 50, message = "Логін від 3 до 50 символів")
    @Pattern(regexp = "[a-zA-Z0-9._-]*", message = "Логін: латинські літери, цифри, крапка, дефіс, підкреслення")
    private String username;

    @NotBlank(message = "Вкажіть пароль")
    @Size(min = 8, max = 72, message = "Пароль від 8 до 72 символів")
    private String password;

    @NotBlank(message = "Повторіть пароль")
    private String confirmPassword;
}
