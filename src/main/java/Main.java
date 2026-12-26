import repository.AccountRepository;
import repository.TransactionRepository;
import repository.TransferRepository;
import service.AccountService;
import ui.Menu;

public class Main {

    public static void main(String[] args) {
        AccountRepository accountRepository = RepositoryFactory.createAccountRepository();
        TransactionRepository transactionRepository =
                RepositoryFactory.createTransactionRepository();
        TransferRepository transferRepository =
                RepositoryFactory.createTransferRepository();

        AccountService service = new AccountService(
                accountRepository,
                transactionRepository,
                transferRepository
        );

        Menu menu = new Menu(service);
        menu.start();
    }
}