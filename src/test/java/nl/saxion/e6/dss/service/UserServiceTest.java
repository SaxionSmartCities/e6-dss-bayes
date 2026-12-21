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
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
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
    @DisplayName("findUserBySubject should return Optional containing user when user exists")
    void testFindUserBySubject_Found() {
        User user = new User();
        user.setEmailAddress("test@saxion.nl");
        user.setIssuer("https://auth.saxion.nl");
        user.setSubject("subject-54");

        when(userDao.findUserBySubject("https://auth.saxion.nl", "subject-54")).thenReturn(user);

        Optional<User> result = userService.findUserBySubject("https://auth.saxion.nl", "subject-54");

        assertTrue(result.isPresent());
        assertEquals("test@saxion.nl", result.get().getEmailAddress());
        verify(userDao).findUserBySubject("https://auth.saxion.nl", "subject-54");
    }

    @Test
    @DisplayName("findUserBySubject should return Optional.empty when NoResultException is thrown")
    void testFindUserBySubject_NotFound() {
        when(userDao.findUserBySubject("https://auth.saxion.nl", "missing-subject"))
                .thenThrow(new NoResultException("User not found"));

        Optional<User> result = userService.findUserBySubject("https://auth.saxion.nl", "missing-subject");

        assertFalse(result.isPresent());
        verify(userDao).findUserBySubject("https://auth.saxion.nl", "missing-subject");
    }

    @Test
    @DisplayName("syncUser should update and return existing user when user exists")
    void testSyncUser_ExistingUser() {
        User existingUser = new User();
        existingUser.setId(101L);
        existingUser.setIssuer("https://auth.saxion.nl");
        existingUser.setSubject("subject-54");
        existingUser.setEmailAddress("old@saxion.nl");

        User incomingUser = new User();
        incomingUser.setIssuer("https://auth.saxion.nl");
        incomingUser.setSubject("subject-54");
        incomingUser.setEmailAddress("updated@saxion.nl");

        when(userDao.findUserBySubject("https://auth.saxion.nl", "subject-54")).thenReturn(existingUser);

        User result = userService.syncUser(incomingUser);

        assertNotNull(result);
        assertEquals(101L, result.getId());
        assertEquals("updated@saxion.nl", result.getEmailAddress());
        verify(userDao).findUserBySubject("https://auth.saxion.nl", "subject-54");
        verify(userDao, never()).save(any());
    }

    @Test
    @DisplayName("syncUser should create and return new user when user does not exist and id is null")
    void testSyncUser_NewUser() {
        User user = new User();
        user.setIssuer("https://auth.saxion.nl");
        user.setSubject("subject-54");
        user.setEmailAddress("new@saxion.nl");

        User savedUser = new User();
        savedUser.setId(101L);
        savedUser.setIssuer("https://auth.saxion.nl");
        savedUser.setSubject("subject-54");
        savedUser.setEmailAddress("new@saxion.nl");

        when(userDao.findUserBySubject("https://auth.saxion.nl", "subject-54"))
                .thenThrow(new NoResultException("User not found"));
        when(userDao.save(user)).thenReturn(savedUser);

        User result = userService.syncUser(user);

        assertNotNull(result);
        assertEquals(101L, result.getId());
        assertEquals("new@saxion.nl", result.getEmailAddress());
        verify(userDao).findUserBySubject("https://auth.saxion.nl", "subject-54");
        verify(userDao).save(user);
    }

    @Test
    @DisplayName("syncUser should throw IllegalStateException when user does not exist but already has an id")
    void testSyncUser_ExistingIdThrows() {
        User existing = new User();
        existing.setId(99L);
        existing.setIssuer("https://auth.saxion.nl");
        existing.setSubject("subject-54");

        when(userDao.findUserBySubject("https://auth.saxion.nl", "subject-54"))
                .thenThrow(new NoResultException("User not found"));

        IllegalStateException ex = assertThrows(IllegalStateException.class, () -> userService.syncUser(existing));
        assertTrue(ex.getMessage().contains("Attempt to overwrite existing user: 99"));
        verify(userDao).findUserBySubject("https://auth.saxion.nl", "subject-54");
        verify(userDao, never()).save(any());
    }
}
