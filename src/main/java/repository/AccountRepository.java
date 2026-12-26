package repository;
import model.BankAccount;
import java.util.List;

public interface AccountRepository {
    int count();
    void save(BankAccount account);
    BankAccount findByNumber(String accountNumber);
    List<BankAccount> findAll();
    void delete(String accountNumber);
    void update(BankAccount account);
}