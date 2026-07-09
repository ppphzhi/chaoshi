package com.campus.market.service;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.UserMapper;
import com.campus.market.model.User;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {
    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    @Test
    void blackBox_loadUserByUsernameReturnsUserDetails() {
        User user = user(1L, "alice", "encoded", "ROLE_USER", true);
        when(userMapper.findByUsername("alice")).thenReturn(user);

        UserDetails details = userService.loadUserByUsername("alice");

        assertEquals("alice", details.getUsername());
        assertEquals("encoded", details.getPassword());
        assertTrue(details.isEnabled());
        assertFalse(details.getAuthorities().isEmpty());
    }

    @Test
    void blackBox_loadUserByUsernameThrowsWhenMissing() {
        when(userMapper.findByUsername("missing")).thenReturn(null);

        assertThrows(UsernameNotFoundException.class, () -> userService.loadUserByUsername("missing"));
    }

    @Test
    void blackBox_registerNewUserReturnsSanitizedUser() {
        User user = user(null, "alice", "plain-secret", null, true);
        user.setNickname("Alice");
        when(userMapper.findByUsername("alice")).thenReturn(null);
        when(passwordEncoder.encode("plain-secret")).thenReturn("encoded-secret");
        doAnswer(invocation -> {
            User inserted = invocation.getArgument(0);
            assertEquals("encoded-secret", inserted.getPassword());
            assertEquals("ROLE_USER", inserted.getRole());
            return 1;
        }).when(userMapper).insert(any(User.class));

        User result = userService.register(user);

        assertSame(user, result);
        assertEquals("ROLE_USER", result.getRole());
        assertNull(result.getPassword());
        verify(userMapper).insert(user);
    }

    @Test
    void whiteBox_registerDuplicateSkipsPasswordEncodingAndInsert() {
        User existing = user(1L, "alice", "encoded", "ROLE_USER", true);
        when(userMapper.findByUsername("alice")).thenReturn(existing);

        User user = user(null, "alice", "plain-secret", null, true);
        user.setNickname("Alice");

        assertThrows(BusinessException.class, () -> userService.register(user));

        verify(passwordEncoder, never()).encode(anyString());
        verify(userMapper, never()).insert(any(User.class));
    }

    @Test
    void whiteBox_registerRejectsBlankFieldsBeforeMapperLookup() {
        User user = user(null, " ", "", null, true);
        user.setNickname(" ");

        assertThrows(BusinessException.class, () -> userService.register(user));

        verify(userMapper, never()).findByUsername(anyString());
        verify(passwordEncoder, never()).encode(anyString());
    }

    @Test
    void blackBox_profileFoundMasksPassword() {
        User user = user(1L, "alice", "encoded", "ROLE_USER", true);
        when(userMapper.findById(1L)).thenReturn(user);

        User result = userService.profile(1L);

        assertSame(user, result);
        assertNull(result.getPassword());
    }

    @Test
    void blackBox_profileMissingThrowsBusinessException() {
        when(userMapper.findById(404L)).thenReturn(null);

        assertThrows(BusinessException.class, () -> userService.profile(404L));
    }

    @Test
    void whiteBox_submitVerifyRejectsBlankFieldsBeforeMapperUpdate() {
        User user = user(1L, "alice", null, "ROLE_USER", true);
        user.setRealName(" ");
        user.setCampusNo("2026001");

        assertThrows(BusinessException.class, () -> userService.submitVerify(user));

        verify(userMapper, never()).submitVerify(any(User.class));
    }

    @Test
    void blackBox_submitVerifyAcceptsRequiredFields() {
        User user = user(1L, "alice", null, "ROLE_USER", true);
        user.setRealName("Alice");
        user.setCampusNo("2026001");

        userService.submitVerify(user);

        verify(userMapper).submitVerify(user);
    }

    @Test
    void whiteBox_updateVerifyRejectsUnknownStatusBeforeMapperUpdate() {
        assertThrows(BusinessException.class, () -> userService.updateVerify(1L, "WAITING"));

        verify(userMapper, never()).updateVerify(any(Long.class), anyString());
    }

    @Test
    void whiteBox_updateRoleRejectsUnknownRoleBeforeMapperUpdate() {
        assertThrows(BusinessException.class, () -> userService.updateRole(1L, "ROLE_GUEST"));

        verify(userMapper, never()).updateRole(any(Long.class), anyString());
    }

    @Test
    void whiteBox_updateProfileRejectsBlankNicknameBeforeMapperUpdate() {
        User user = user(1L, "alice", null, "ROLE_USER", true);
        user.setNickname(" ");

        assertThrows(BusinessException.class, () -> userService.updateProfile(user));

        verify(userMapper, never()).updateProfile(any(User.class));
    }

    @Test
    void whiteBox_listMasksEveryUserPassword() {
        User alice = user(1L, "alice", "encoded-a", "ROLE_USER", true);
        User bob = user(2L, "bob", "encoded-b", "ROLE_ADMIN", true);
        when(userMapper.list("a", "APPROVED")).thenReturn(Arrays.asList(alice, bob));

        List<User> result = userService.list("a", "APPROVED");

        assertEquals(2, result.size());
        assertNull(result.get(0).getPassword());
        assertNull(result.get(1).getPassword());
    }

    private static User user(Long id, String username, String password, String role, Boolean enabled) {
        User user = new User();
        user.setId(id);
        user.setUsername(username);
        user.setPassword(password);
        user.setRole(role);
        user.setEnabled(enabled);
        return user;
    }
}
