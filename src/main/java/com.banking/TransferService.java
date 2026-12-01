
package com.banking;

public class TransferService {

    private final AccountService accountService;
    private final NotificationService notificationService;

    public TransferService(
            AccountService accountService,
            NotificationService notificationService) {

        this.accountService = accountService;
        this.notificationService = notificationService;
    }

    public String transfer(
            Long fromAccount,
            Long toAccount,
            double amount) {

        if (!Double.isFinite(amount) || amount <= 0) {
            return "INVALID_AMOUNT";
        }
        if (!accountService.accountExists(fromAccount)) {
            return "SOURCE_ACCOUNT_NOT_FOUND";
        }
        if (!accountService.accountExists(toAccount)) {
            return "DESTINATION_ACCOUNT_NOT_FOUND";
        }
        if (!(accountService.getBalance(fromAccount) >= amount)) {
            return "INSUFFICIENT_FUNDS";
        }

        accountService.withdraw(fromAccount, amount);
        accountService.deposit(toAccount, amount);
        notificationService.sendNotification(fromAccount, "Transfer completed successfully.");
        return "SUCCESS";
    }
}
