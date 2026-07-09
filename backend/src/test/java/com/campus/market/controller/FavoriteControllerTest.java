package com.campus.market.controller;

import com.campus.market.exception.BusinessException;
import com.campus.market.mapper.FavoriteMapper;
import com.campus.market.model.LoginUser;
import com.campus.market.model.Product;
import com.campus.market.model.RespBean;
import com.campus.market.model.User;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FavoriteControllerTest {
    @Mock
    private FavoriteMapper favoriteMapper;

    @InjectMocks
    private FavoriteController favoriteController;

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void addPersistsFavoriteWithCurrentUser() {
        authenticate(7L);

        favoriteController.add(11L);

        verify(favoriteMapper).insert(7L, 11L);
    }

    @Test
    void removeRejectsMissingFavoriteBeforeClaimingSuccess() {
        authenticate(7L);
        when(favoriteMapper.delete(7L, 11L)).thenReturn(0);

        assertThrows(BusinessException.class, () -> favoriteController.remove(11L));
    }

    @Test
    void removeReturnsSuccessWhenFavoriteExists() {
        authenticate(7L);
        when(favoriteMapper.delete(7L, 11L)).thenReturn(1);

        RespBean<Void> result = favoriteController.remove(11L);

        assertEquals("鍙栨秷鏀惰棌鎴愬姛", result.getMsg());
        verify(favoriteMapper).delete(7L, 11L);
    }

    @Test
    void listReturnsCurrentUsersFavorites() {
        authenticate(7L);
        List<Product> favorites = Collections.singletonList(new Product());
        when(favoriteMapper.listByUser(7L)).thenReturn(favorites);

        RespBean<List<Product>> result = favoriteController.list();

        assertEquals(favorites, result.getData());
        verify(favoriteMapper).listByUser(7L);
    }

    private static void authenticate(Long userId) {
        User user = new User();
        user.setId(userId);
        user.setRole("ROLE_USER");
        LoginUser loginUser = new LoginUser(user);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(loginUser, null, loginUser.getAuthorities()));
    }
}
