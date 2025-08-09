import java.util.concurrent.Semaphore;

public class ProducerConsumerDemo {
    public static void main(String[] args) {
        BufferPool bufferPool = new BufferPool(3); // 3 个缓冲区
        Semaphore semaphore = new Semaphore(2); // 限制同时只能有 2 个消费者访问

        new Producer(bufferPool).start();

        for (int i = 1; i <= 5; i++) {
            new Consumer(bufferPool, i, semaphore).start();
        }
    }
}
