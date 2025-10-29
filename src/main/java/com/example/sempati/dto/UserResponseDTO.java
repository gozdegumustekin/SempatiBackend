package com.example.sempati.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class UserResponseDTO {

    private Long id;
    private String name;
    private String surname;
    private String email;
    private String phone;

    @JsonIgnore
    private String password;

    public static UserResponseDTO fromUser(com.example.sempati.model.User user) {
        UserResponseDTO dto = new UserResponseDTO();
        dto.setId(user.getId());
        dto.setName(user.getName());
        dto.setSurname(user.getSurname());
        dto.setEmail(user.getEmail());
        dto.setPhone(user.getPhone());
        // password ve diğer UserDetails alanları dahil edilmiyor
        return dto;
    }
}
