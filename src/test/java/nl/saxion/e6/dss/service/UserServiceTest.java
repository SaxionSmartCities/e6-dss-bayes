package nl.saxion.e6.dss.service;

import jakarta.persistence.NoResultException;
import nl.saxion.e6.dss.domain.User;
import nl.saxion.e6.dss.repository.UserDao;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.slf4j.Logger;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserDao userDao;

    @Mock
    private Logger log;

    @InjectMocks
    private UserService userService;

    @Test
    @DisplayName("findUser should return Optional containing user when user exists")
    void testFindUser_Found() {
        User user = new User();
        user.setEmailAddress("test@saxion.nl");
        user.setIssuer("https://auth.saxion.nl");

        when(userDao.findUser("test@saxion.nl", "https://auth.saxion.nl")).thenReturn(user);

        Optional<User> result = userService.findUser("test@saxion.nl", "https://auth.saxion.nl");

        assertTrue(result.isPresent());
        assertEquals("test@saxion.nl", result.get().getEmailAddress());
        verify(userDao).findUser("test@saxion.nl", "https://auth.saxion.nl");
    }

    @Test
    @DisplayName("findUser should return Optional.empty when NoResultException is thrown")
    void testFindUser_NotFound() {
        when(userDao.findUser("missing@saxion.nl", "https://auth.saxion.nl"))
                .thenThrow(new NoResultException("User not found"));

        Optional<User> result = userService.findUser("missing@saxion.nl", "https://auth.saxion.nl");

        assertFalse(result.isPresent());
        verify(userDao).findUser("missing@saxion.nl", "https://auth.saxion.nl");
    }

    @Test
    @DisplayName("createUser should save and return user when id is null")
    void testCreateUser_Success() {
        User user = new User();
        user.setEmailAddress("new@saxion.nl");

        User savedUser = new User();
        savedUser.setId(101L);
        savedUser.setEmailAddress("new@saxion.nl");

        when(userDao.save(user)).thenReturn(savedUser);

        User result = userService.createUser(user);

        assertNotNull(result);
        assertEquals(101L, result.getId());
        verify(userDao).save(user);
    }

    @Test
    @DisplayName("createUser should throw IllegalStateException when user already has an id")
    void testCreateUser_ExistingIdThrows() {
        User existing = new User();
        existing.setId(99L);

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> userService.createUser(existing));
        assertTrue(ex.getMessage().contains("Attempt to overwrite existing user: 99"));
    }
}
