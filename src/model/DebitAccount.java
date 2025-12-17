package model;

public class DebitAccount extends Account {
    public DebitAccount(Customer owner) {
        super(owner);
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: Сумма снятия должна быть больше 0");

            Transaction transaction = new Transaction(
                    this.getAccountNumber(),
                    this.getAccountNumber(),
                    amount,
                    Transaction.TransactionType.WITHDRAWAL,
                    false,  // success = false
                    "Сумма снятия должна быть больше 0"  // message
            );
            super.addTransaction(transaction);
            return false;
        }

        if (amount > this.balance) {
            System.out.println("Ошибка: Недостаточно средств на дебетовом счёте");
            System.out.printf("Текущий баланс: %.2f, запрошено: %.2f%n", balance, amount);

            Transaction transaction = new Transaction(
                    this.getAccountNumber(),
                    this.getAccountNumber(),
                    amount,
                    Transaction.TransactionType.WITHDRAWAL,
                    false,  // success = false
                    "Недостаточно средств"  // message
            );
            super.addTransaction(transaction);
            return false;
        }

        this.balance -= amount;
        // Создаем УСПЕШНУЮ транзакцию
        Transaction transaction = new Transaction(
                this.getAccountNumber(),
                this.getAccountNumber(),
                amount,
                Transaction.TransactionType.WITHDRAWAL,
                true,   // success = true
                "OK"    // message
        );
        super.addTransaction(transaction);
        System.out.printf("Со счёта %s снято %.2f. Новый баланс: %.2f%n",
                getAccountNumber(), amount, balance);
        return true;
    }

    @Override
    public String toString() {
        return String.format("[Дебетовый] %s", super.toString());
    }
}