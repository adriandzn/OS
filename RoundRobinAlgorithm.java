import java.util.ArrayList;
import java.util.List;

public class RoundRobinAlgorithm {

	//Stores the input values and calculated times for one process. 
    public static class Process {
        public String id;
        public int arrivalTime;
        public int burstTime;
        public int remainingTime;
        public int completionTime;
        public int turnaroundTime;
        public int waitingTime;
        public int responseTime;
        public int firstStartTime;
        public int inputOrder;

        public Process(String id, int arrivalTime, int burstTime, int inputOrder) {
            this.id = id;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.remainingTime = burstTime;
            this.inputOrder = inputOrder;
            this.firstStartTime = -1;
            this.responseTime = -1;
        }
    }

    //Represents one continous block in the Gantt Chart
    public static class Segment {
        public String processID;
        public int startTime;
        public int endTime;

        public Segment(String processID, int startTime, int endTime) {
            this.processID = processID;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    // Array-based Round Robin implementation, following the pasted program.
    // Each process is represented by its index in the input arrays.
    public static int executeRoundRobin(List<Process> processes, int quantum,
                                  List<Segment> gantt, List<String> queueLog) {
        int n = processes.size();

        int[] at = new int[n];
        int[] bt = new int[n];
        int[] rt = new int[n];
        int[] ct = new int[n];
        int[] tat = new int[n];
        int[] wt = new int[n];
        int[] response = new int[n];
        int[] firstStart = new int[n];
        boolean[] added = new boolean[n];

        // A fixed integer array is used as the ready queue, just like the
        // pasted implementation. front removes; rear appends.
        int[] queue = new int[2000000];
        int front = 0;
        int rear = 0;
        int time = 0;
        int completed = 0;

        for (int i = 0; i < n; i++) {
            at[i] = processes.get(i).arrivalTime;
            bt[i] = processes.get(i).burstTime;
            rt[i] = bt[i];
            firstStart[i] = -1;
            response[i] = 0;
        }

        // Add processes that have arrived at the initial time.
        rear = queueUpdation(time, n, at, added, queue, rear);

        while (completed < n) {
            // If no process is ready, move time forward to the next arrival.
            if (front == rear) {
                int nextArrival = Integer.MAX_VALUE;
                for (int i = 0; i < n; i++) {
                    if (!added[i] && at[i] < nextArrival) {
                        nextArrival = at[i];
                    }
                }

                if (nextArrival != Integer.MAX_VALUE && nextArrival > time) {
                    queueLog.add("TIME " + time + "\n  CPU IDLE until time "
                            + nextArrival + ". No process is ready.");
                    addSegment(gantt, "IDLE", time, nextArrival);
                    time = nextArrival;
                }
                rear = queueUpdation(time, n, at, added, queue, rear);
                continue;
            }

            int current = queue[front++];

            StringBuilder snapshot = new StringBuilder();
            snapshot.append("TIME ").append(time).append("\n");
            snapshot.append("  RUNNING: ").append(processes.get(current).id)
                    .append(" [Remaining: ").append(rt[current]).append("]\n");
            snapshot.append("  READY QUEUE: ");
            if (front == rear) {
                snapshot.append("EMPTY");
            } else {
                for (int i = front; i < rear; i++) {
                    snapshot.append(processes.get(queue[i]).id);
                    if (i < rear - 1) snapshot.append(" -> ");
                }
            }
            snapshot.append("\n  TIME QUANTUM: ").append(quantum);
            queueLog.add(snapshot.toString());

            if (firstStart[current] == -1) {
                firstStart[current] = time;
                response[current] = firstStart[current] - at[current];
            }

            int startTime = time;
            int executionTime = Math.min(quantum, rt[current]);
            rt[current] -= executionTime;
            time += executionTime;
            addSegment(gantt, processes.get(current).id, startTime, time);

            // Add every process that arrived during this time slice before
            // placing the interrupted process at the back of the queue.
            rear = queueUpdation(time, n, at, added, queue, rear);

            if (rt[current] > 0) {
                rear = queueMaintainence(queue, rear, current);
                queueLog.add("  " + processes.get(current).id
                        + " used its time quantum and was placed at the end "
                        + "of the ready queue. Remaining time: "
                        + rt[current] + ".");
            } else {
                ct[current] = time;
                completed++;
                queueLog.add("  " + processes.get(current).id
                        + " COMPLETED at time " + time + ".");
            }
        }

        // Calculate CT, TAT and WT using the same array-based formulas.
        for (int i = 0; i < n; i++) {
            tat[i] = ct[i] - at[i];
            wt[i] = tat[i] - bt[i];

            Process process = processes.get(i);
            process.completionTime = ct[i];
            process.turnaroundTime = tat[i];
            process.waitingTime = wt[i];
            process.responseTime = response[i];
        }

        return time;
    }

    // Adds newly arrived processes to the integer-array ready queue once.
    private static int queueUpdation(int currentTime, int n, int[] at,
                              boolean[] added, int[] queue, int rear) {
        for (int i = 0; i < n; i++) {
            if (at[i] <= currentTime && !added[i]) {
                queue[rear++] = i;
                added[i] = true;
            }
        }
        return rear;
    }

    // Places a process that did not finish within its quantum at the rear.
    private static int queueMaintainence(int[] queue, int rear, int processIndex) {
        queue[rear++] = processIndex;
        return rear;
    }

    private static void addSegment(List<Segment> gantt, String processID,
                            int start, int end) {
        if (!gantt.isEmpty()) {
            Segment last = gantt.get(gantt.size() - 1);
            if (last.processID.equals(processID) && last.endTime == start) {
                last.endTime = end;
                return;
            }
        }
        gantt.add(new Segment(processID, start, end));
    }
}
