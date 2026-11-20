import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;

public class Task1Test {
    public static void main(String[] args) throws InterruptedException {
        final int ACCOUNT_COUNT = 100;
        final int THREAD_COUNT = 2000;
        final int TRANSFERS_PER_THREAD = 10;

        Bank bank = new Bank();
        List<Account> accounts = new ArrayList<>();

        long initialTotalBalance = 0;
        for (int i = 0; i < ACCOUNT_COUNT; i++) {
            int balance = ThreadLocalRandom.current().nextInt(1000, 10001);
            accounts.add(new Account(i, balance));
            initialTotalBalance += balance;
        }

        System.out.println("=== Task 1: Concurrent Bank Transfers ===");
        System.out.println("Total accounts created : " + ACCOUNT_COUNT);
        System.out.println("Initial total money    : " + initialTotalBalance);
        System.out.println("Running " + (THREAD_COUNT * TRANSFERS_PER_THREAD) + " transfers across " + THREAD_COUNT + " threads...");

        ExecutorService executor = Executors.newFixedThreadPool(100);
        for (int i = 0; i < THREAD_COUNT; i++) {
            executor.submit(() -> {
                ThreadLocalRandom random = ThreadLocalRandom.current();
                for (int j = 0; j < TRANSFERS_PER_THREAD; j++) {
                    Account from = accounts.get(random.nextInt(ACCOUNT_COUNT));
                    Account to = accounts.get(random.nextInt(ACCOUNT_COUNT));
                    int amount = random.nextInt(1, 500);
                    bank.transfer(from, to, amount);
                }
            });
        }

        executor.shutdown();
        executor.awaitTermination(1, TimeUnit.MINUTES);

        long finalTotalBalance = 0;
        boolean hasNegativeBalance = false;
        for (Account acc : accounts) {
            finalTotalBalance += acc.getBalance();
            if (acc.getBalance() < 0) {
                hasNegativeBalance = true;
            }
        }

        System.out.println("Final total money      : " + finalTotalBalance);
        System.out.println("Negative balances found: " + hasNegativeBalance);
        System.out.println("Balances match         : " + (initialTotalBalance == finalTotalBalance));
    }
}
