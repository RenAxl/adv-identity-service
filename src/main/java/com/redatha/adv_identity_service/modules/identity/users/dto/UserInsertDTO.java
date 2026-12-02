package com.redatha.adv_identity_service.modules.identity.users.dto;

import com.redatha.adv_identity_service.modules.identity.users.constants.UserConstants;
import com.redatha.adv_identity_service.modules.identity.users.validation.UserInsertValid;
import com.redatha.adv_identity_service.modules.identity.users.model.Address;

import javax.validation.constraints.Email;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Size;
import javax.validation.Valid;
import java.io.Serializable;

@UserInsertValid
public class UserInsertDTO implements Serializable {
    private static final long serialVersionUID = 1L;

    @Size(min = UserConstants.NAME_MIN_LENGTH, max = UserConstants.NAME_MAX_LENGTH,
            message = UserConstants.NAME_LENGTH)
    @NotBlank(message = UserConstants.REQUIRED_FIELD)
    private String name;

    @NotBlank(message = UserConstants.REQUIRED_FIELD)
    @Email(message = UserConstants.INVALID_EMAIL)
    private String email;

    @NotBlank(message = UserConstants.REQUIRED_FIELD)
    private String telephone;

    @Valid
    @NotNull(message = UserConstants.REQUIRED_FIELD)
    private Address address;


    public UserInsertDTO() {
    }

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

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public Address getAddress() {
        return address;
    }

    public void setAddress(Address address) {
        this.address = address;
    }


}
