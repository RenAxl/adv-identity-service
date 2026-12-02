package com.redatha.adv_identity_service.modules.identity.users.service;

import com.redatha.adv_identity_service.common.exception.DatabaseException;
import com.redatha.adv_identity_service.common.exception.ResourceNotFoundException;
import com.redatha.adv_identity_service.modules.identity.users.constants.UserConstants;
import com.redatha.adv_identity_service.modules.identity.users.dto.UserDTO;
import com.redatha.adv_identity_service.modules.identity.users.dto.UserInsertDTO;
import com.redatha.adv_identity_service.modules.identity.users.dto.UserPhotoDTO;
import com.redatha.adv_identity_service.modules.identity.users.dto.UserUpdateDTO;
import com.redatha.adv_identity_service.modules.identity.users.mapper.UserMapper;
import com.redatha.adv_identity_service.modules.identity.users.model.User;
import com.redatha.adv_identity_service.modules.identity.users.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import javax.persistence.EntityNotFoundException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class UserServiceTests {

    @Mock
    private UserRepository repository;

    @Mock
    private UserMapper mapper;

    @InjectMocks
    private UserServiceImpl service;

    private User user;
    private UserDTO userDTO;

    @BeforeEach
    void setUp() {
        user = new User();
        user.setId(1L);
        user.setName("Joao");
        user.setEmail("joao@email.com");
        user.setActive(true);

        userDTO = new UserDTO();
        userDTO.setId(1L);
        userDTO.setName("Joao");
    }

    @Test
    void findAllPagedShouldReturnPageOfUsers() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        Page<User> users = new PageImpl<>(Collections.singletonList(user));

        when(repository.find("Joao", pageRequest)).thenReturn(users);
        when(mapper.toDTO(user)).thenReturn(userDTO);

        Page<UserDTO> resultado = service.findAllPaged("Joao", pageRequest);

        assertEquals(1L, resultado.getTotalElements());
        assertEquals(1L, resultado.getContent().get(0).getId());
        assertEquals("Joao", resultado.getContent().get(0).getName());
        verify(repository).find("Joao", pageRequest);
    }

    @Test
    void findAllPagedShouldThrowExceptionWhenRepositoryFails() {
        PageRequest pageRequest = PageRequest.of(0, 10);
        when(repository.find("Joao", pageRequest))
                .thenThrow(new DataAccessResourceFailureException("Erro no banco"));

        assertThrows(DataAccessResourceFailureException.class,
                () -> service.findAllPaged("Joao", pageRequest));

        verify(mapper, never()).toDTO(any());
    }

    @Test
    void findByIdShouldReturnUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));
        when(mapper.toDTO(user)).thenReturn(userDTO);

        UserDTO resultado = service.findById(1L);

        assertNotNull(resultado);
        assertEquals(1L, resultado.getId());
        assertEquals("Joao", resultado.getName());
        verify(repository).findById(1L);
    }

    @Test
    void findByIdShouldThrowExceptionWhenUserDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.findById(1L));

        assertEquals(UserConstants.USER_NOT_FOUND, exception.getMessage());
        verify(mapper, never()).toDTO(any());
    }

    @Test
    void insertShouldSaveUser() {
        UserInsertDTO insertDTO = new UserInsertDTO();
        user.setPassword("senha");

        when(mapper.toEntity(insertDTO)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toDTO(user)).thenReturn(userDTO);

        UserDTO resultado = service.insert(insertDTO);

        assertEquals(userDTO, resultado);
        assertNull(user.getPassword());
        assertFalse(user.getActive());
        verify(repository).save(user);
    }

    @Test
    void insertShouldThrowExceptionWhenRepositoryFails() {
        UserInsertDTO insertDTO = new UserInsertDTO();

        when(mapper.toEntity(insertDTO)).thenReturn(user);
        when(repository.save(user))
                .thenThrow(new DataAccessResourceFailureException("Erro no banco"));

        assertThrows(DataAccessResourceFailureException.class,
                () -> service.insert(insertDTO));

        verify(mapper, never()).toDTO(any());
    }

    @Test
    void updateShouldUpdateUser() {
        UserUpdateDTO updateDTO = new UserUpdateDTO();

        when(repository.getOne(1L)).thenReturn(user);
        when(repository.save(user)).thenReturn(user);
        when(mapper.toDTO(user)).thenReturn(userDTO);

        UserDTO resultado = service.update(1L, updateDTO);

        verify(mapper).updateEntity(user, updateDTO);
        verify(repository).save(user);
        assertEquals(userDTO, resultado);
    }

    @Test
    void updateShouldThrowExceptionWhenUserDoesNotExist() {
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        when(repository.getOne(1L)).thenThrow(new EntityNotFoundException());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.update(1L, updateDTO));

        assertEquals(UserConstants.USER_NOT_FOUND, exception.getMessage());
        verify(mapper, never()).updateEntity(any(), any());
        verify(repository, never()).save(any());
    }

    @Test
    void deleteShouldDeleteUser() {
        when(repository.findById(1L)).thenReturn(Optional.of(user));

        service.delete(1L);

        verify(repository).deleteById(1L);
    }

    @Test
    void deleteShouldThrowExceptionWhenIdDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Optional.empty());

        ResourceNotFoundException exception = assertThrows(ResourceNotFoundException.class,
                () -> service.delete(1L));

        assertEquals(UserConstants.ID_NOT_FOUND, exception.getMessage());
        verify(repository, never()).deleteById(any());
    }

    @Test
    void deleteAllShouldDeleteAllUsers() {
        User segundoUsuario = new User();
        segundoUsuario.setId(2L);

        List<Long> ids = Arrays.asList(1L, 2L);
        List<User> users = Arrays.asList(user, segundoUsuario);
        when(repository.findAllById(ids)).thenReturn(users);

        service.deleteAll(ids);

        verify(repository).deleteAll(users);
    }

    @Test
    void deleteAllShouldThrowExceptionWhenIdListIsEmpty() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.deleteAll(Collections.emptyList()));

        assertEquals(UserConstants.EMPTY_ID_LIST, exception.getMessage());
        verify(repository, never()).findAllById(any());
        verify(repository, never()).deleteAll(any());
    }

    @Test
    void changeActiveStatusShouldChangeStatus() {
        when(repository.updateActiveById(1L, false)).thenReturn(1);

        service.changeActiveStatus(1L, false);

        verify(repository).updateActiveById(1L, false);
    }

    @Test
    void changeActiveStatusShouldThrowExceptionWhenDatabaseFails() {
        when(repository.updateActiveById(1L, false))
                .thenThrow(new DataAccessResourceFailureException("Erro no banco"));

        DatabaseException exception = assertThrows(DatabaseException.class,
                () -> service.changeActiveStatus(1L, false));

        assertEquals(UserConstants.STATUS_CHANGE_ERROR, exception.getMessage());
    }

    @Test
    void getUserPhotoByIdShouldReturnPhoto() {
        byte[] foto = new byte[]{1, 2, 3};
        user.setPhoto(foto);
        user.setPhotoContentType("image/png");
        when(repository.findById(1L)).thenReturn(Optional.of(user));

        UserPhotoDTO resultado = service.getUserPhotoById(1L);

        assertNotNull(resultado);
        assertArrayEquals(foto, resultado.getPhoto());
        assertEquals("image/png", resultado.getContentType());
    }

    @Test
    void getUserPhotoByIdShouldThrowExceptionWhenIdIsNull() {
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
                () -> service.getUserPhotoById(null));

        assertEquals(UserConstants.NULL_ID, exception.getMessage());
        verify(repository, never()).findById(any());
    }
}
