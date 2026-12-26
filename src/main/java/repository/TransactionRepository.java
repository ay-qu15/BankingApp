package repository;
import model.Transaction;
import java.util.List;

public interface TransactionRepository {
    void save(Transaction transaction);
    Transaction findById(long transactionId);
    List<Transaction> findAll();
    List<Transaction> findByAccount(String accountNumber);
}