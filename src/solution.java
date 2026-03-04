import java.util.*;
import java.util.stream.Collectors;

public class TransactionFraudSystem {

    static class Transaction {
        int id;
        double amount;
        String merchant;
        String account;
        long timestamp;

        public Transaction(int id, double amount,
                           String merchant,
                           String account,
                           long timestamp) {
            this.id = id;
            this.amount = amount;
            this.merchant = merchant;
            this.account = account;
            this.timestamp = timestamp;
        }
    }

    // 1️⃣ Classic Two-Sum
    public static List<int[]> findTwoSum(List<Transaction> txns, double target) {

        Map<Double, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : txns) {

            double complement = target - t.amount;

            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }

            map.put(t.amount, t);
        }

        return result;
    }

    // 2️⃣ Two-Sum with Time Window
    public static List<int[]> findTwoSumWithWindow(
            List<Transaction> txns,
            double target,
            long windowMillis) {

        Map<Double, Transaction> map = new HashMap<>();
        Queue<Transaction> window = new LinkedList<>();
        List<int[]> result = new ArrayList<>();

        for (Transaction t : txns) {

            while (!window.isEmpty() &&
                    t.timestamp - window.peek().timestamp > windowMillis) {

                Transaction old = window.poll();
                map.remove(old.amount);
            }

            double complement = target - t.amount;

            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }

            map.put(t.amount, t);
            window.add(t);
        }

        return result;
    }

    // 3️⃣ K-Sum
    public static List<List<Integer>> kSum(
            List<Transaction> txns,
            int k,
            double target) {

        List<List<Integer>> result = new ArrayList<>();
        txns.sort(Comparator.comparingDouble(t -> t.amount));
        kSumHelper(txns, 0, k, target,
                new ArrayList<>(), result);
        return result;
    }

    private static void kSumHelper(List<Transaction> txns,
                                   int start,
                                   int k,
                                   double target,
                                   List<Integer> path,
                                   List<List<Integer>> result) {

        if (k == 0 && Math.abs(target) < 0.0001) {
            result.add(new ArrayList<>(path));
            return;
        }

        if (k == 0) return;

        for (int i = start; i < txns.size(); i++) {

            path.add(txns.get(i).id);

            kSumHelper(txns,
                    i + 1,
                    k - 1,
                    target - txns.get(i).amount,
                    path,
                    result);

            path.remove(path.size() - 1);
        }
    }

    // 4️⃣ Duplicate Detection
    public static Map<String, Set<String>> detectDuplicates(
            List<Transaction> txns) {

        Map<String, Set<String>> map = new HashMap<>();

        for (Transaction t : txns) {

            String key = t.amount + "|" + t.merchant;

            map.putIfAbsent(key, new HashSet<>());
            map.get(key).add(t.account);
        }

        return map.entrySet()
                .stream()
                .filter(e -> e.getValue().size() > 1)
                .collect(Collectors.toMap(
                        Map.Entry::getKey,
                        Map.Entry::getValue
                ));
    }

    // Demo
    public static void main(String[] args) {

        long now = System.currentTimeMillis();

        List<Transaction> transactions = Arrays.asList(
                new Transaction(1, 500, "Store A", "acc1", now),
                new Transaction(2, 300, "Store B", "acc2", now + 1000),
                new Transaction(3, 200, "Store C", "acc3", now + 2000),
                new Transaction(4, 500, "Store A", "acc4", now + 3000)
        );

        System.out.println("Two-Sum (500):");
        for (int[] pair : findTwoSum(transactions, 500)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nTwo-Sum with 1-hour window:");
        for (int[] pair :
                findTwoSumWithWindow(transactions,
                        500,
                        60 * 60 * 1000)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nK-Sum (k=3, target=1000):");
        System.out.println(kSum(transactions, 3, 1000));

        System.out.println("\nDuplicate Detection:");
        System.out.println(detectDuplicates(transactions));
    }
}