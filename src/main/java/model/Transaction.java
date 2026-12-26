package model;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Transaction {
    private long transactionId;
    private TransactionType type;
    private String sourceAccount;
    private String destinationAccount;
    private BigDecimal amount;
    private LocalDateTime timestamp;
    private TransactionStatus status;

    public Transaction(TransactionType type,
                       String sourceAccount,
                       String destinationAccount,
                       BigDecimal amount,
                       LocalDateTime timestamp,
                       TransactionStatus status) {

        this(
                0,
                type,
                sourceAccount,
                destinationAccount,
                amount,
                timestamp,
                status
        );
    }

    public Transaction(TransactionType type,
                       String sourceAccount,
                       String destinationAccount,
                       BigDecimal amount,
                       TransactionStatus status) {

        this(
                0,
                type,
                sourceAccount,
                destinationAccount,
                amount,
                LocalDateTime.now(),
                status
        );
    }

    public Transaction(long transactionId,
                       TransactionType type,
                       String sourceAccount,
                       String destinationAccount,
                       BigDecimal amount,
                       LocalDateTime timestamp,
                       TransactionStatus status) {

        this.transactionId = transactionId;
        this.type = type;
        this.sourceAccount = sourceAccount;
        this.destinationAccount = destinationAccount;
        this.amount = amount;
        this.timestamp = timestamp;
        this.status = status;
    }


    public TransactionType getType(){
        return type;
    }

    public String getSourceAccount() {
        return sourceAccount;
    }

    public String getDestinationAccount() {
        return destinationAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public TransactionStatus getStatus() {
        return status;
    }

    public long getTransactionId() {
        return transactionId;
    }

    @Override
    public String toString() {
        return "Type: " + type +
                "\nSource Account: " + sourceAccount +
                "\nDestination Account: " + destinationAccount +
                "\nAmount: " + String.format("%.2f", amount) +
                "\nTimestamp: " + timestamp +
                "\nStatus: " + status +
                "\n";
    }
}

