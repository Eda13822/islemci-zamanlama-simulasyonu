
package test1;

import java.util.Scanner;
import java.util.ArrayDeque;
import java.util.Queue;

class SchedulingProcess {
    int pid;
    int arrivalTime;
    int burstTime;
    int waitingTime;
    int turnaroundTime;
    int completionTime;
    int remainingTime;

    SchedulingProcess(int pid, int arrivalTime, int burstTime) {
        this.pid = pid;
        this.arrivalTime = arrivalTime;
        this.burstTime = burstTime;
        this.remainingTime = burstTime;
    }
}

public class CPUScheduling {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("CPU SCHEDULING SIMULATION");
        System.out.println("-------------------------");

        System.out.print("Enter number of processes: ");
        int n = input.nextInt();

        if (n <= 0 || n > 20) {
            System.out.println("Invalid process number!");
            input.close();
            return;
        }

        SchedulingProcess[] processes = new SchedulingProcess[n];

        for (int i = 0; i < n; i++) {

            System.out.println("\nProcess P" + (i + 1));

            System.out.print("Arrival Time: ");
            int arrival = input.nextInt();

            System.out.print("Burst Time: ");
            int burst = input.nextInt();

            if (arrival < 0 || burst <= 0) {
                System.out.println("Invalid time value!");
                input.close();
                return;
            }

            processes[i] = new SchedulingProcess(i + 1, arrival, burst);
        }

        System.out.println("\nPROCESS INFORMATION");
        System.out.println("PID\tArrival\tBurst");

        for (SchedulingProcess p : processes) {
            System.out.println(
                "P" + p.pid + "\t" +
                p.arrivalTime + "\t" +
                p.burstTime
            );
        }

        // FCFS SCHEDULING ALGORITHM

        System.out.println("\nFCFS SCHEDULING");

        boolean[] completed = new boolean[n];

        int currentTime = 0;
        double totalWaitingTime = 0;
        double totalTurnaroundTime = 0;

        System.out.println("\nGANTT CHART:");

        for (int i = 0; i < n; i++) {

            int selected = -1;

            for (int j = 0; j < n; j++) {

                if (!completed[j] &&
                    processes[j].arrivalTime <= currentTime) {

                    if (selected == -1 ||
                        processes[j].arrivalTime <
                        processes[selected].arrivalTime) {

                        selected = j;
                    }
                }
            }

            if (selected == -1) {

                int nextArrival = Integer.MAX_VALUE;

                for (int j = 0; j < n; j++) {
                    if (!completed[j] &&
                        processes[j].arrivalTime < nextArrival) {

                        nextArrival = processes[j].arrivalTime;
                    }
                }

                currentTime = nextArrival;
                continue;
            }

            SchedulingProcess p = processes[selected];

            int startTime = currentTime;

            currentTime += p.burstTime;

            p.completionTime = currentTime;

            p.turnaroundTime =
                p.completionTime - p.arrivalTime;

            p.waitingTime =
                p.turnaroundTime - p.burstTime;

            completed[selected] = true;

            totalWaitingTime += p.waitingTime;
            totalTurnaroundTime += p.turnaroundTime;

            System.out.println(
                "P" + p.pid + " : " +
                startTime + " - " + currentTime
            );
        }

        System.out.println("\nFCFS RESULTS");

        System.out.println("PID\tWaiting\tTurnaround\tCompletion");

        for (SchedulingProcess p : processes) {

            System.out.println(
                "P" + p.pid + "\t" +
                p.waitingTime + "\t" +
                p.turnaroundTime + "\t\t" +
                p.completionTime
            );
        }

        System.out.println("\nAverage Waiting Time: " +
            totalWaitingTime / n);

        System.out.println("Average Turnaround Time: " +
            totalTurnaroundTime / n);

        // SJF SCHEDULING ALGORITHM

        System.out.println("\nSJF SCHEDULING");

        boolean[] sjfCompleted = new boolean[n];

        int sjfTime = 0;
        double sjfTotalWaiting = 0;
        double sjfTotalTurnaround = 0;
        int sjfCompletedCount = 0;

        System.out.println("\nGANTT CHART:");

        while (sjfCompletedCount < n) {

            int selected = -1;

            for (int j = 0; j < n; j++) {

                if (!sjfCompleted[j] &&
                    processes[j].arrivalTime <= sjfTime) {

                    if (selected == -1 ||
                        processes[j].burstTime <
                        processes[selected].burstTime) {

                        selected = j;
                    }
                }
            }

            if (selected == -1) {

                sjfTime++;

                continue;
            }

            SchedulingProcess p = processes[selected];

            int startTime = sjfTime;

            sjfTime += p.burstTime;

            p.completionTime = sjfTime;

            p.turnaroundTime =
                p.completionTime - p.arrivalTime;

            p.waitingTime =
                p.turnaroundTime - p.burstTime;

            sjfCompleted[selected] = true;
            sjfCompletedCount++;

            sjfTotalWaiting += p.waitingTime;
            sjfTotalTurnaround += p.turnaroundTime;

            System.out.println(
                "P" + p.pid + " : " +
                startTime + " - " + sjfTime
            );
        }

        System.out.println("\nSJF RESULTS");

        System.out.println("PID\tWaiting\tTurnaround\tCompletion");

        for (SchedulingProcess p : processes) {

            System.out.println(
                "P" + p.pid + "\t" +
                p.waitingTime + "\t" +
                p.turnaroundTime + "\t\t" +
                p.completionTime
            );
        }

        System.out.println("\nAverage Waiting Time: " +
            sjfTotalWaiting / n);

        System.out.println("Average Turnaround Time: " +
            sjfTotalTurnaround / n);

        // ROUND ROBIN SCHEDULING ALGORITHM

        System.out.println("\nROUND ROBIN SCHEDULING");

        System.out.print("Enter Time Quantum: ");
        int quantum = input.nextInt();

        if (quantum <= 0) {
            System.out.println("Invalid Time Quantum!");
            input.close();
            return;
        }

        Queue<Integer> queue = new ArrayDeque<>();
        boolean[] added = new boolean[n];

        int rrTime = 0;
        int rrCompleted = 0;

        double rrTotalWaiting = 0;
        double rrTotalTurnaround = 0;

        // Reset remaining times
        for (int i = 0; i < n; i++) {
            processes[i].remainingTime = processes[i].burstTime;
        }

        System.out.println("\nROUND ROBIN GANTT CHART:");

        while (rrCompleted < n) {

            // Add arrived processes to queue
            for (int i = 0; i < n; i++) {
                if (!added[i] &&
                    processes[i].arrivalTime <= rrTime) {

                    queue.add(i);
                    added[i] = true;
                }
            }

            // CPU is idle
            if (queue.isEmpty()) {
                rrTime++;
                continue;
            }

            int index = queue.poll();

            SchedulingProcess p = processes[index];

            int startTime = rrTime;

            int executionTime = Math.min(
                quantum, p.remainingTime
            );

            rrTime += executionTime;
            p.remainingTime -= executionTime;

            System.out.println(
                "P" + p.pid + " : " +
                startTime + " - " + rrTime
            );

            // Add newly arrived processes
            for (int i = 0; i < n; i++) {
                if (!added[i] &&
                    processes[i].arrivalTime <= rrTime) {

                    queue.add(i);
                    added[i] = true;
                }
            }

            if (p.remainingTime > 0) {

                queue.add(index);

            } else {

                p.completionTime = rrTime;

                p.turnaroundTime =
                    p.completionTime - p.arrivalTime;

                p.waitingTime =
                    p.turnaroundTime - p.burstTime;

                rrTotalWaiting += p.waitingTime;
                rrTotalTurnaround += p.turnaroundTime;

                rrCompleted++;
            }
        }

        System.out.println("\nROUND ROBIN RESULTS");

        System.out.println("PID\tWaiting\tTurnaround\tCompletion");

        for (SchedulingProcess p : processes) {

            System.out.println(
                "P" + p.pid + "\t" +
                p.waitingTime + "\t" +
                p.turnaroundTime + "\t\t" +
                p.completionTime
            );
        }

        System.out.println("\nAverage Waiting Time: " +
            rrTotalWaiting / n);

        System.out.println("Average Turnaround Time: " +
            rrTotalTurnaround / n);

        // ALGORITHM COMPARISON

        System.out.println("\n==================================");
        System.out.println("CPU SCHEDULING COMPARISON");
        System.out.println("==================================");

        System.out.printf("%-15s %-20s %-20s%n",
            "Algorithm", "Avg Waiting", "Avg Turnaround");

        System.out.printf("%-15s %-20.2f %-20.2f%n",
            "FCFS",
            totalWaitingTime / n,
            totalTurnaroundTime / n);

        System.out.printf("%-15s %-20.2f %-20.2f%n",
            "SJF",
            sjfTotalWaiting / n,
            sjfTotalTurnaround / n);

        System.out.printf("%-15s %-20.2f %-20.2f%n",
            "Round Robin",
            rrTotalWaiting / n,
            rrTotalTurnaround / n);

        System.out.println("==================================");

        input.close();
    }
}
