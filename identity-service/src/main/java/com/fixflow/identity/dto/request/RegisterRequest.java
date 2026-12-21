package com.fixflow.identity.dto.request;

import com.fixflow.identity.constant.ValidationConstants;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RegisterRequest {

    @NotBlank(message = ValidationConstants.FIRST_NAME_REQUIRED)
    @Size(min = ValidationConstants.FIRST_NAME_MIN_LENGTH, max = ValidationConstants.FIRST_NAME_MAX_LENGTH,
            message = ValidationConstants.FIRST_NAME_SIZE)
    private String firstName;

    @NotBlank(message = ValidationConstants.LAST_NAME_REQUIRED)
    @Size(min = ValidationConstants.LAST_NAME_MIN_LENGTH, max = ValidationConstants.LAST_NAME_MAX_LENGTH,
            message = ValidationConstants.LAST_NAME_SIZE)
    private String lastName;

    @NotBlank(message = ValidationConstants.EMAIL_REQUIRED)
    @Email(message = ValidationConstants.EMAIL_INVALID)
    @Size(max = ValidationConstants.EMAIL_MAX_LENGTH, message = ValidationConstants.EMAIL_MAX_SIZE)
    private String email;

    @NotBlank(message = ValidationConstants.PASSWORD_REQUIRED)
    @Size(min = ValidationConstants.PASSWORD_MIN_LENGTH, max = ValidationConstants.PASSWORD_MAX_LENGTH,
            message = ValidationConstants.PASSWORD_MIN_SIZE)
    private String password;

    @Pattern(regexp = ValidationConstants.PHONE_PATTERN, message = ValidationConstants.PHONE_INVALID)
    private String phoneNumber;
}
