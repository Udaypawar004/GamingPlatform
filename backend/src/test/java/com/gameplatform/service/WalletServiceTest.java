package com.gameplatform.service;

import com.gameplatform.model.User;
import com.gameplatform.model.Wallet;
import com.gameplatform.model.WalletTransaction;
import com.gameplatform.repository.WalletRepository;
import com.gameplatform.repository.WalletTransactionRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class WalletServiceTest {

    @Mock
    private WalletRepository walletRepository;

    @Mock
    private WalletTransactionRepository transactionRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private WalletService walletService;

    private User testUser;
    private Wallet testWallet;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        
        testUser = new User();
        testUser.setId("user123");
        testUser.setEmail("test@example.com");
        
        testWallet = new Wallet("user123");
        testWallet.setId("wallet123");
        testWallet.setBalance("real_money", 10000L); // ₹100
    }

    @Test
    void testSpend_SufficientBalance() {
        when(userService.getUserByEmail("test@example.com")).thenReturn(testUser);
        when(walletRepository.findByUserId("user123")).thenReturn(Optional.of(testWallet));
        when(transactionRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());
        when(walletRepository.save(any(Wallet.class))).thenReturn(testWallet);
        when(transactionRepository.save(any(WalletTransaction.class))).thenReturn(new WalletTransaction());

        Map<String, Object> result = walletService.spend("test@example.com", 5000L, "real_money", "game", "key123");

        assertEquals("COMPLETED", result.get("status"));
        assertEquals(5000L, testWallet.getBalance("real_money"));
    }

    @Test
    void testSpend_InsufficientBalance() {
        when(userService.getUserByEmail("test@example.com")).thenReturn(testUser);
        when(walletRepository.findByUserId("user123")).thenReturn(Optional.of(testWallet));
        when(transactionRepository.findByIdempotencyKey("key123")).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> {
            walletService.spend("test@example.com", 15000L, "real_money", "game", "key123");
        });
    }
}