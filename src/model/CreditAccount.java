package model;

public class CreditAccount extends Account {
    private final double creditLimit;
    private double availableCredit;

    public CreditAccount(Customer owner, double creditLimit) {
        super(owner);
        this.creditLimit = creditLimit;
        this.availableCredit = creditLimit;
        this.balance = 0; // Начальный баланс кредитного счёта
    }

    @Override
    public boolean withdraw(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: Сумма снятия должна быть больше 0");
            return false;
        }

        double totalAvailable = this.balance + availableCredit;

        if (amount > totalAvailable) {
            System.out.println("Ошибка: Превышен доступный лимит");
            System.out.printf("Баланс: %.2f, Кредитный лимит: %.2f, Доступно: %.2f, Запрошено: %.2f%n",
                    balance, creditLimit, totalAvailable, amount);
            return false;
        }

        // Сначала используем собственные средства, потом кредитные
        if (amount <= this.balance) {
            this.balance -= amount;
        } else {
            double creditNeeded = amount - this.balance;
            this.balance = 0;
            this.availableCredit -= creditNeeded;
        }

        Transaction transaction = new Transaction(
                this.getAccountNumber(),
                this.getAccountNumber(),
                amount,
                Transaction.TransactionType.WITHDRAWAL,
                false,
                "Сумма снятия должна быть больше 0"
        );
        super.addTransaction(transaction);
        System.out.printf("Со счёта %s снято %.2f. Баланс: %.2f, Доступный кредит: %.2f%n",
                getAccountNumber(), amount, balance, availableCredit);
        return true;
    }

    @Override
    public boolean deposit(double amount) {
        if (amount <= 0) {
            System.out.println("Ошибка: Сумма пополнения должна быть больше 0");
            return false;
        }

        // Сначала погашаем кредитную задолженность
        double creditUsed = creditLimit - availableCredit;

        if (creditUsed > 0) {
            if (amount <= creditUsed) {
                availableCredit += amount;
                System.out.printf("Погашена кредитная задолженность на %.2f%n", amount);
            } else {
                availableCredit = creditLimit;
                double remainingAmount = amount - creditUsed;
                this.balance += remainingAmount;
                System.out.printf("Погашена кредитная задолженность на %.2f. Остаток %.2f зачислен на баланс%n",
                        creditUsed, remainingAmount);
            }
        } else {
            this.balance += amount;
        }

        Transaction transaction = new Transaction(
                this.getAccountNumber(),
                this.getAccountNumber(),
                amount,
                Transaction.TransactionType.DEPOSIT,
                false,
                "Превышен доступный лимит"
        );
        transactions.add(transaction);
        System.out.printf("Счёт %s пополнен на %.2f. Баланс: %.2f, Доступный кредит: %.2f%n",
                getAccountNumber(), amount, balance, availableCredit);
        return true;
    }

    // Геттеры для кредитного счёта
    public double getCreditLimit() {
        return creditLimit;
    }

    public double getAvailableCredit() {
        return availableCredit;
    }

    public double getCreditUsed() {
        return creditLimit - availableCredit;
    }

    @Override
    public String toString() {
        return String.format("[Кредитный] %s, Лимит: %.2f, Доступно: %.2f",
                super.toString(), creditLimit, availableCredit);
    }
}