import java.util.LinkedList;
import java.util.List;

class SharedList {
    private final List<Integer> list = new LinkedList<>();
    private final int LIMIT = 10;

    // Região crítica: métodos synchronized controlam o acesso concorrente à lista
    public synchronized void add(int value) throws InterruptedException {
        // Enquanto a lista estiver cheia, a thread produtora espera
        while (list.size() == LIMIT) {
            wait();  // Libera o lock e espera
        }
        // *** REGIÃO CRÍTICA: Escrita na lista compartilhada ***
        list.add(value);
        System.out.println("Produzido: " + value);
        notify();  // Notifica a thread consumidora que há dados
    }

    // Região crítica: métodos synchronized controlam o acesso concorrente à lista
    public synchronized int remove() throws InterruptedException {
        // Enquanto a lista estiver vazia, a thread consumidora espera
        while (list.isEmpty()) {
            wait();  // Libera o lock e espera
        }
        // *** REGIÃO CRÍTICA: Leitura/remoção na lista compartilhada ***
        int value = list.remove(0);
        notify();  // Notifica a thread produtora que há espaço
        return value;
    }
}

class Producer extends Thread {
    private final SharedList sharedList;

    public Producer(SharedList sharedList) {
        this.sharedList = sharedList;
    }

    @Override
    public void run() {
        int value = 0;
        try {
            while (true) {
                sharedList.add(value++);
                Thread.sleep(100);  // Simula tempo de produção
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

class Consumer extends Thread {
    private final SharedList sharedList;

    public Consumer(SharedList sharedList) {
        this.sharedList = sharedList;
    }

    @Override
    public void run() {
        try {
            while (true) {
                int value = sharedList.remove();
                System.out.println("Consumido: " + value);
                Thread.sleep(150);  // Simula tempo de consumo
            }
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }
}

public class Main {
    public static void main(String[] args) {
        SharedList sharedList = new SharedList();

        // Cria e inicia as threads T1 (produtora) e T2 (consumidora)
        Thread t1 = new Producer(sharedList);
        Thread t2 = new Consumer(sharedList);

        t1.start();
        t2.start();
    }
}
