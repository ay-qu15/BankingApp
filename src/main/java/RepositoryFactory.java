import repository.AccountRepository;
import repository.PostgresAccountRepository;
import repository.PostgresTransactionRepository;
import repository.PostgresTransferRepository;
import repository.TransactionRepository;
import repository.TransferRepository;

public final class RepositoryFactory {

    private RepositoryFactory() {
        // Prevent instantiation.
    }

    public static AccountRepository createAccountRepository() {
        return new PostgresAccountRepository();
    }

    public static TransactionRepository createTransactionRepository() {
        return new PostgresTransactionRepository();
    }

    public static TransferRepository createTransferRepository() {
        return new PostgresTransferRepository();
    }
}