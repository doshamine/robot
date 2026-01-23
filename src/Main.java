import java.util.*;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.stream.Collectors;

public class Main {
    public static int threadsNum = 1000;
    public static String letters = "RLRFR";
    public static int routeLength = 100;
    public static final Map<Integer, Integer> sizeToFreq = new HashMap<>();

    public static void main(String[] args) {
        Thread counterThread = new Thread(() -> {
            while (!Thread.interrupted()) {
                synchronized (sizeToFreq) {
                    try {
                        sizeToFreq.wait();
                        int maxNum = 0;
                        int maxFreq = 0;

                        for (Map.Entry<Integer, Integer> entry : sizeToFreq.entrySet()) {
                            if (entry.getValue() > maxNum) {
                                maxNum = entry.getValue();
                                maxFreq = entry.getKey();
                            }
                        }

                        System.out.println("Лидер среди частот: " + maxFreq);
                    } catch (InterruptedException e) {
                        System.out.println("Подсчет окончен");
                        return;
                    }
                }
            }
        });
        counterThread.start();

        ExecutorService threadPool = Executors.newFixedThreadPool(threadsNum);
        for (int i = 0; i < threadsNum; i++) {
            threadPool.submit(() -> {
                String route = generateRoute(letters, routeLength);
                int rightAmount = (int) route.chars().filter(c -> c == 'R').count();
                synchronized (sizeToFreq) {
                    int freq = sizeToFreq.getOrDefault(rightAmount, 0);
                    sizeToFreq.put(rightAmount, ++freq);
                    sizeToFreq.notify();
                }
            });
        }

        threadPool.shutdown();
        counterThread.interrupt();

        Map<Integer, Integer> sortedFreq = sizeToFreq.entrySet()
                        .stream()
                        .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                        .collect(Collectors.toMap(
                                Map.Entry::getKey, Map.Entry::getValue,
                                (oldValue, newValue) -> oldValue, LinkedHashMap::new
                        )
        );

        Set<Map.Entry<Integer, Integer>> entrySet = sortedFreq.entrySet();
        Iterator<Map.Entry<Integer, Integer>> iterator = entrySet.iterator();
        Map.Entry<Integer, Integer> firstEntry = iterator.next();
        System.out.println(
            "Самое частое количество повторений: " + firstEntry.getKey()
            + " (встретилось " + firstEntry.getValue() + " раз)"
        );

        System.out.println("Другие размеры:");
        while (iterator.hasNext()) {
            Map.Entry<Integer, Integer> entry = iterator.next();
            System.out.println("- " + entry.getKey() + " (" + entry.getValue() + " раз)");
        }
    }

    public static String generateRoute(String letters, int length) {
        Random random = new Random();
        StringBuilder route = new StringBuilder();
        for (int i = 0; i < length; i++) {
            route.append(letters.charAt(random.nextInt(letters.length())));
        }
        return route.toString();
    }
}
