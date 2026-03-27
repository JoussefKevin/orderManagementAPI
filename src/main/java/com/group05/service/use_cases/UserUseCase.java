package com.group05.service.use_cases;

import com.group05.dto.UserRequestDTO;
import com.group05.dto.UserResponseDTO;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface UserUseCase {
    UserResponseDTO createUser(UserRequestDTO userDTO);
    Page<UserResponseDTO> findAll(Pageable pageable);
}
