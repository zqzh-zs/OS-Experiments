import java.util.Random;
import java.util.concurrent.Semaphore;

class Buffer {
    private Integer item = null;

    public synchronized boolean isEmpty() {
        return item == null;
    }

    public synchronized boolean isFull() {
        return item != null;
    }

    public synchronized boolean produce(int newItem) {
        if (item != null) return false;
        item = newItem;
        return true;
    }

    public synchronized Integer consume() {
        if (item == null) return null;
        int result = item;
        item = null;
        return result;
    }
}

class BufferPool {
    private final Buffer[] buffers;

    public BufferPool(int size) {
        buffers = new Buffer[size];
        for (int i = 0; i < size; i++) {
            buffers[i] = new Buffer();
        }
    }

    public synchronized void produce(int item) throws InterruptedException {
        while (true) {
            for (int i = 0; i < buffers.length; i++) {
                if (buffers[i].produce(item)) {
                    System.out.println("生产者生产了: " + item + " 放入缓冲区 #" + i);
                    notifyAll(); // 唤醒等待的消费者
                    return;
                }
            }
            System.out.println("所有缓冲区已满，生产者等待...");
            wait(); // 等待直到有空的缓冲区
        }
    }

    public synchronized int consume(int consumerId) throws InterruptedException {
        while (true) {
            for (int i = 0; i < buffers.length; i++) {
                Integer item = buffers[i].consume();
                if (item != null) {
                    System.out.println("消费者 #" + consumerId + " 从缓冲区 #" + i + " 消费了: " + item);
                    notifyAll(); // 唤醒等待的生产者
                    return item;
                }
            }
            System.out.println("所有缓冲区为空，消费者 #" + consumerId + " 等待...");
            wait(); // 等待直到有产品可消费
        }
    }
}

class Producer extends Thread {
    private final BufferPool bufferPool;

    public Producer(BufferPool bufferPool) {
        this.bufferPool = bufferPool;
    }

    @Override
    public void run() {
        int item = 0;
        while (true) {
            try {
                bufferPool.produce(item++);
                Thread.sleep(50);
            } catch (InterruptedException ignored) {}
        }
    }
}

class Consumer extends Thread {
    private final BufferPool bufferPool;
    private final int id;
    private final Semaphore semaphore;
    private final Random random = new Random();

    public Consumer(BufferPool bufferPool, int id, Semaphore semaphore) {
        this.bufferPool = bufferPool;
        this.id = id;
        this.semaphore = semaphore;
    }

    @Override
    public void run() {
        while (true) {
            try {
                semaphore.acquire();
                bufferPool.consume(id);
                semaphore.release();

                // 随机消费时间：100 ~ 1000 毫秒
                int sleepTime = 100 + random.nextInt(900);
                Thread.sleep(sleepTime);
            } catch (InterruptedException ignored) {}
        }
    }
}

