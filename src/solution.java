import java.util.*;

public class ParkingLotSystem {

    private static final int SIZE = 500;
    private static final double HOURLY_RATE = 5.0;

    private final ParkingSpot[] table;
    private int occupiedCount = 0;
    private int totalProbes = 0;
    private int totalParks = 0;

    static class ParkingSpot {
        String licensePlate;
        long entryTime;
        SpotStatus status;

        ParkingSpot() {
            this.status = SpotStatus.EMPTY;
        }
    }

    enum SpotStatus {
        EMPTY,
        OCCUPIED,
        DELETED
    }

    public ParkingLotSystem() {
        table = new ParkingSpot[SIZE];
        for (int i = 0; i < SIZE; i++) {
            table[i] = new ParkingSpot();
        }
    }

    // Custom hash function
    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % SIZE;
    }

    // Park vehicle
    public String parkVehicle(String licensePlate) {

        if ((double) occupiedCount / SIZE >= 0.7) {
            return "Parking Full or Load Factor High!";
        }

        int index = hash(licensePlate);
        int probes = 0;

        while (table[index].status == SpotStatus.OCCUPIED) {
            index = (index + 1) % SIZE;
            probes++;
        }

        table[index].licensePlate = licensePlate;
        table[index].entryTime = System.currentTimeMillis();
        table[index].status = SpotStatus.OCCUPIED;

        occupiedCount++;
        totalProbes += probes;
        totalParks++;

        return "Assigned spot #" + index + " (" + probes + " probes)";
    }

    // Exit vehicle
    public String exitVehicle(String licensePlate) {

        int index = hash(licensePlate);
        int probes = 0;

        while (table[index].status != SpotStatus.EMPTY && probes < SIZE) {

            if (table[index].status == SpotStatus.OCCUPIED &&
                    table[index].licensePlate.equals(licensePlate)) {

                long durationMillis =
                        System.currentTimeMillis() - table[index].entryTime;

                double hours = durationMillis / (1000.0 * 60 * 60);
                double fee = hours * HOURLY_RATE;

                table[index].status = SpotStatus.DELETED;
                occupiedCount--;

                return "Spot #" + index +
                        " freed, Duration: " +
                        String.format("%.2f", hours) +
                        "h, Fee: $" +
                        String.format("%.2f", fee);
            }

            index = (index + 1) % SIZE;
            probes++;
        }

        return "Vehicle not found!";
    }

    // Find nearest available spot (from entrance = index 0)
    public int findNearestAvailable() {

        for (int i = 0; i < SIZE; i++) {
            if (table[i].status != SpotStatus.OCCUPIED) {
                return i;
            }
        }

        return -1;
    }

    // Statistics
    public String getStatistics() {

        double occupancy =
                (occupiedCount * 100.0) / SIZE;

        double avgProbes =
                totalParks == 0 ? 0 :
                        (double) totalProbes / totalParks;

        return "Occupancy: " +
                String.format("%.2f", occupancy) +
                "%, Avg Probes: " +
                String.format("%.2f", avgProbes);
    }

    // Demo
    public static void main(String[] args)
            throws InterruptedException {

        ParkingLotSystem lot =
                new ParkingLotSystem();

        System.out.println(
                lot.parkVehicle("ABC-1234")
        );

        System.out.println(
                lot.parkVehicle("ABC-1235")
        );

        System.out.println(
                lot.parkVehicle("XYZ-9999")
        );

        Thread.sleep(2000);

        System.out.println(
                lot.exitVehicle("ABC-1234")
        );

        System.out.println(
                lot.getStatistics()
        );
    }
}