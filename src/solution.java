import java.util.*;

public class UsernameAvailabilityChecker {

    // username -> userId
    private Map<String, Integer> userDatabase;

    // username -> attempt count
    private Map<String, Integer> attemptFrequency;

    public UsernameAvailabilityChecker() {
        userDatabase = new HashMap<>();
        attemptFrequency = new HashMap<>();

        // Preload some users
        userDatabase.put("john_doe", 1);
        userDatabase.put("admin", 2);
        userDatabase.put("user123", 3);
    }

    // O(1) availability check
    public boolean checkAvailability(String username) {
        attemptFrequency.put(username,
                attemptFrequency.getOrDefault(username, 0) + 1);

        return !userDatabase.containsKey(username);
    }

    // Suggest alternatives
    public List<String> suggestAlternatives(String username) {
        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String suggestion = username + i;
            if (!userDatabase.containsKey(suggestion)) {
                suggestions.add(suggestion);
            }
        }

        String dotVersion = username.replace("_", ".");
        if (!userDatabase.containsKey(dotVersion)) {
            suggestions.add(dotVersion);
        }

        return suggestions;
    }

    // Get most attempted username
    public String getMostAttempted() {
        String mostAttempted = null;
        int maxCount = 0;

        for (Map.Entry<String, Integer> entry : attemptFrequency.entrySet()) {
            if (entry.getValue() > maxCount) {
                maxCount = entry.getValue();
                mostAttempted = entry.getKey();
            }
        }

        return mostAttempted + " (" + maxCount + " attempts)";
    }

    // Register user
    public void registerUser(String username, int userId) {
        userDatabase.put(username, userId);
    }

    public static void main(String[] args) {

        UsernameAvailabilityChecker checker =
                new UsernameAvailabilityChecker();

        System.out.println("john_doe available? "
                + checker.checkAvailability("john_doe"));

        System.out.println("jane_smith available? "
                + checker.checkAvailability("jane_smith"));

        System.out.println("Suggestions for john_doe: "
                + checker.suggestAlternatives("john_doe"));

        System.out.println("Most Attempted: "
                + checker.getMostAttempted());
    }
}