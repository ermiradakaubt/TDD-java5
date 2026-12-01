
package com.banking;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TransferServiceTest {

    @Mock
    private AccountService accountService;

    @Mock
    private NotificationService notificationService;

    @InjectMocks
    private TransferService transferService;

    @ParameterizedTest
    @ValueSource(doubles = {0.0, -1.0, Double.NaN, Double.POSITIVE_INFINITY})
    void shouldRejectInvalidAmounts(double amount) {
        assertEquals("INVALID_AMOUNT", transferService.transfer(1L, 2L, amount));
        verifyNoInteractions(accountService, notificationService);
    }

    @Test
    void shouldRejectMissingSourceAccount() {
        when(accountService.accountExists(1L)).thenReturn(false);

        assertEquals("SOURCE_ACCOUNT_NOT_FOUND", transferService.transfer(1L, 2L, 200.0));

        verify(accountService).accountExists(1L);
        verifyNoMoreInteractions(accountService);
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectMissingDestinationAccount() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(false);

        assertEquals("DESTINATION_ACCOUNT_NOT_FOUND", transferService.transfer(1L, 2L, 200.0));

        verify(accountService).accountExists(1L);
        verify(accountService).accountExists(2L);
        verifyNoMoreInteractions(accountService);
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldRejectInsufficientBalance() {
        when(accountService.accountExists(1L)).thenReturn(true);
        when(accountService.accountExists(2L)).thenReturn(true);
        when(accountService.getBalance(1L)).thenReturn(199.0);

        assertEquals("INSUFFICIENT_FUNDS", transferService.transfer(1L, 2L, 200.0));

        verify(accountService, never()).withdraw(anyLong(), anyDouble());
        verify(accountService, never()).deposit(anyLong(), anyDouble());
        verifyNoInteractions(notificationService);
    }

    @Test
    void shouldTransferMoneySuccessfully() {

        // Arrange
        when(accountService.accountExists(1L))
                .thenReturn(true);

        when(accountService.accountExists(2L))
                .thenReturn(true);

        when(accountService.getBalance(1L))
                .thenReturn(200.0);

        // Act
        String result =
                transferService.transfer(1L, 2L, 200.0);

        // Assert
        assertEquals("SUCCESS", result);

        InOrder order = inOrder(accountService, notificationService);
        order.verify(accountService).withdraw(1L, 200.0);
        order.verify(accountService).deposit(2L, 200.0);
        order.verify(notificationService).sendNotification(eq(1L), anyString());
    }
}
