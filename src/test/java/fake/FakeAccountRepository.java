package test.fake;

import model.BankAccount;
import repository.AccountRepository;

import java.util.ArrayList;
import java.util.List;

// TODO (testing): there are NO actual tests in this project — JUnit is on the classpath (see pom.xml)
//   but this fake is fully commented out and implements nothing. Finish this in-memory fake against
//   the current AccountRepository interface and write unit tests for AccountService (especially the
//   transfer edge cases: same-account, insufficient funds, locked account, atomicity). Fakes let you
//   test the service without a live Postgres.
public class FakeAccountRepository /*implements AccountRepository*/ {
/*
    private final List<BankAccount> accounts = new ArrayList<>();

    @Override
    public List<BankAccount> loadAccounts() {
        return accounts;
    }

    @Override
    public void saveAccounts(List<BankAccount> accounts) {
        this.accounts.clear();
        this.accounts.addAll(accounts);
    }

 */
}