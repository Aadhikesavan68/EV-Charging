
import java.util.*;

public class Main {

    static class Vehicle {
        int id;
        char type;
        int arrivalTime;
        int chargingTime;
        int maxWait;
        int reservedCharger;
        int reservationTime;
        int deadline;

        boolean started = false;
        boolean left = false;

        Vehicle(int id, char type, int arrivalTime,
                int chargingTime, int maxWait,
                int reservedCharger, int reservationTime) {

            this.id = id;
            this.type = type;
            this.arrivalTime = arrivalTime;
            this.chargingTime = chargingTime;
            this.maxWait = maxWait;
            this.reservedCharger = reservedCharger;
            this.reservationTime = reservationTime;

            this.deadline = arrivalTime + maxWait;
        }
    }

    static int getPriority(char type) {
        switch (type) {
            case 'A': return 1;
            case 'F': return 2;
            case 'P': return 3;
            case 'V': return 4;
            default: return 5;
        }
    }

    static Comparator<Vehicle> comparator = (a, b) -> {
        if (getPriority(a.type) != getPriority(b.type)) {
            return getPriority(a.type) - getPriority(b.type);
        }

        if (a.arrivalTime != b.arrivalTime) {
            return a.arrivalTime - b.arrivalTime;
        }

        return a.id - b.id;
    };

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        int M = sc.nextInt();
        int K = sc.nextInt();

        Vehicle[] vehicles = new Vehicle[M];

        // Read vehicle details
        for (int i = 0; i < M; i++) {

            int id = sc.nextInt();
            char type = sc.next().charAt(0);
            int arrivalTime = sc.nextInt();
            int chargingTime = sc.nextInt();
            int maxWait = sc.nextInt();
            int reservedCharger = sc.nextInt();
            int reservationTime = sc.nextInt();

            vehicles[i] = new Vehicle(
                id, type, arrivalTime,
                chargingTime, maxWait,
                reservedCharger, reservationTime
            );
        }

        // Store reservations charger-wise
        List<Integer>[] reservations = new ArrayList[K + 1];

        for (int c = 1; c <= K; c++) {
            reservations[c] = new ArrayList<>();
        }

        for (int i = 0; i < M; i++) {
            if (vehicles[i].reservedCharger != -1) {
                reservations[vehicles[i].reservedCharger].add(i);
            }
        }

        // Sort reservations by reservation time
        for (int c = 1; c <= K; c++) {
            final int charger = c;

            reservations[c].sort((a, b) ->
                Integer.compare(
                    vehicles[a].reservationTime,
                    vehicles[b].reservationTime
                )
            );
        }

        int[] freeAt = new int[K + 1];
        int[] nextRes = new int[K + 1];

        List<Integer> waiting = new ArrayList<>();

        int maxWaitingTime = 0;
        int vehiclesLeft = 0;

        // Simulate time
        for (int t = 0; t <= 50000; t++) {

            // STEP 1: Chargers become free automatically
            // when freeAt[c] <= t.

            // STEP 2: Add newly arrived normal vehicles
            for (int i = 0; i < M; i++) {

                if (vehicles[i].reservedCharger == -1 &&
                    vehicles[i].arrivalTime == t) {

                    waiting.add(i);
                }
            }

            // STEP 3: Start reserved vehicles
            for (int c = 1; c <= K; c++) {

                if (nextRes[c] < reservations[c].size()) {

                    int idx = reservations[c].get(nextRes[c]);

                    if (vehicles[idx].reservationTime == t) {

                        vehicles[idx].started = true;

                        freeAt[c] = t + vehicles[idx].chargingTime;

                        int wait = t - vehicles[idx].arrivalTime;

                        maxWaitingTime = Math.max(
                            maxWaitingTime, wait
                        );

                        nextRes[c]++;
                    }
                }
            }

            // STEP 4: Sort waiting vehicles by priority
            waiting.sort((a, b) ->
                comparator.compare(vehicles[a], vehicles[b])
            );

            // Process chargers in increasing order
            for (int c = 1; c <= K; c++) {

                if (freeAt[c] > t) {
                    continue;
                }

                // Find next reservation
                int nextReservation = Integer.MAX_VALUE;

                if (nextRes[c] < reservations[c].size()) {

                    int idx = reservations[c].get(nextRes[c]);

                    nextReservation =
                        vehicles[idx].reservationTime;
                }

                // Find first eligible waiting vehicle
                for (int j = 0; j < waiting.size(); j++) {

                    int idx = waiting.get(j);

                    Vehicle v = vehicles[idx];

                    if (t + v.chargingTime <= nextReservation) {

                        // Assign charger
                        v.started = true;

                        freeAt[c] = t + v.chargingTime;

                        int wait = t - v.arrivalTime;

                        maxWaitingTime = Math.max(
                            maxWaitingTime, wait
                        );

                        waiting.remove(j);

                        break;
                    }
                }
            }

            // STEP 5: Remove vehicles whose deadline is t
            for (int j = 0; j < waiting.size();) {

                int idx = waiting.get(j);

                if (vehicles[idx].deadline == t) {

                    vehicles[idx].left = true;
                    vehiclesLeft++;

                    waiting.remove(j);

                } else {
                    j++;
                }
            }

            // Check whether all vehicles are processed
            boolean allDone = true;

            for (int i = 0; i < M; i++) {

                if (!vehicles[i].started &&
                    !vehicles[i].left) {

                    allDone = false;
                    break;
                }
            }

            if (allDone) {
                break;
            }
        }

        // Required output
        System.out.println(maxWaitingTime + " " + vehiclesLeft);

        sc.close();
    }
}
