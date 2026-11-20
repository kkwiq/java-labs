import java.util.concurrent.atomic.AtomicInteger;

public class Task2Test {
    public static void main(String[] args) throws InterruptedException {
        final int BUFFER_CAPACITY = 10;
        final int PRODUCER_COUNT = 5;
        final int TRANSLATOR_COUNT = 2;
        final int MESSAGES_TO_READ = 100;

        RingBuffer<String> buffer1 = new RingBuffer<>(BUFFER_CAPACITY);
        RingBuffer<String> buffer2 = new RingBuffer<>(BUFFER_CAPACITY);

        AtomicInteger messageCounter = new AtomicInteger(1);

        System.out.println("=== Task 2: Producer-Consumer with Ring Buffers ===");

        for (int i = 1; i <= PRODUCER_COUNT; i++) {
            final int producerId = i;
            Thread producer = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        int msgNum = messageCounter.getAndIncrement();
                        String msg = "Thread #" + producerId + " generated message #" + msgNum;
                        buffer1.put(msg);
                        Thread.sleep(15);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            producer.setDaemon(true);
            producer.start();
        }

        for (int i = 1; i <= TRANSLATOR_COUNT; i++) {
            final int translatorId = i;
            Thread translator = new Thread(() -> {
                try {
                    while (!Thread.currentThread().isInterrupted()) {
                        String rawMsg = buffer1.take();
                        String translatedMsg = "Translator #" + translatorId + " transferred: [" + rawMsg + "]";
                        buffer2.put(translatedMsg);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            translator.setDaemon(true);
            translator.start();
        }

        for (int i = 1; i <= MESSAGES_TO_READ; i++) {
            String finalMsg = buffer2.take();
            System.out.printf("%3d. %s%n", i, finalMsg);
        }

        System.out.println("=== Successfully read 100 messages. Main thread exiting (daemons stop automatically). ===");
    }
}