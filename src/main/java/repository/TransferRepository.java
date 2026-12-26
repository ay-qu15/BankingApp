package repository;

import model.BankAccount;
import model.Transaction;

public interface TransferRepository {

    void transfer(BankAccount from,
                  BankAccount to,
                  Transaction transaction);
}