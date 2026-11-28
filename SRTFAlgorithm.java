import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class SRTFAlgorithm {

	// PROCESS AND GANTT CHART DATA
    // Stores the input and calculated values for one process
    // Stores the details and computed times of each process
    public static class Process {
        public String id;             // Process name, such as P1 or P2
        public int arrivalTime;       // Time when the process enters the ready queue
        public int burstTime;         // Total CPU time needed by the process
        public int remainingTime;     // CPU time the process still needs
        public int completionTime;    // Time when the process finishes
        public int turnaroundTime;    // Completion Time - Arrival Time
        public int waitingTime;       // Turnaround Time - Burst Time
        public int responseTime = -1; // First time the process gets the CPU
        public int inputOrder;        // Original row position in the input table

        public Process(String id, int arrivalTime, int burstTime, int inputOrder) {
            this.id = id;
            this.arrivalTime = arrivalTime;
            this.burstTime = burstTime;
            this.remainingTime = burstTime;
            this.inputOrder = inputOrder;
        }
    }

    // Stores one block in the Gantt Chart and its start/end time
    public static class Segment {
        public String processID; // Process shown in this Gantt Chart block
        public int startTime;    // Start of this block
        public int endTime;      // End of this block

        public Segment(String processID, int startTime, int endTime) {
            this.processID = processID;
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }

    // SRTF ALGORITHM
    // At every time unit, choose the arrived process with the shortest
    // remaining burst time. This is preemptive, so the choice is checked again.
    public static void executeSRTF(List<Process> processes,
                             List<Segment> gantt,
                             List<String> queueLog) {
        // Step 1: Sort processes by arrival time, like the reference code
        List<Process> sorted = new ArrayList<Process>(processes);
        sorted.sort(Comparator.comparingInt(p -> p.arrivalTime));

        int time = 0;
        int completed = 0;
        int total = sorted.size();

        // Continue until every process has finished
        while (completed < total) {
            Process running = null;
            List<Process> readyQueue = new ArrayList<Process>();

            // Step 2: Find the arrived process with the shortest remaining time
            for (Process p : sorted) {
                if (p.arrivalTime <= time && p.remainingTime > 0 &&
                        (running == null ||
                         p.remainingTime < running.remainingTime)) {
                    running = p;
                }

                if (p.arrivalTime <= time && p.remainingTime > 0) {
                    readyQueue.add(p);
                }
            }

            // Step 3: If no process is ready, move time forward while CPU is idle
            if (running == null) {
                queueLog.add("TIME " + time + "\n  CPU IDLE - No process has arrived.");
                addSegment(gantt, "IDLE", time, time + 1);
                time++;
                continue;
            }

            // Step 4: Sort the queue only for displaying it on the screen
            // The running process was already selected using the reference logic
            readyQueue.sort(Comparator
                    .comparingInt((Process p) -> p.remainingTime)
                    .thenComparingInt(p -> p.arrivalTime)
                    .thenComparingInt(p -> p.inputOrder));

            // Step 5: Record response time the first time this process runs
            if (running.responseTime == -1) {
                running.responseTime = time - running.arrivalTime;
            }

            StringBuilder snapshot = new StringBuilder("TIME " + time + "\n");
            for (int i = 0; i < readyQueue.size(); i++) {
                Process p = readyQueue.get(i);
                snapshot.append("  ").append(p.id)
                        .append(" [Remaining: ").append(p.remainingTime)
                        .append(", ").append(p == running ? "RUNNING" : "READY")
                        .append("]");
                if (i < readyQueue.size() - 1) snapshot.append("  ->");
                snapshot.append("\n");
            }
            queueLog.add(snapshot.toString());

            // Step 6: Run the selected process for one time unit
            addSegment(gantt, running.id, time, time + 1);
            running.remainingTime--;
            time++;

            // Step 7: If no time is left, calculate its final times
            if (running.remainingTime == 0) {
                running.completionTime = time;
                running.turnaroundTime = time - running.arrivalTime;
                running.waitingTime = running.turnaroundTime - running.burstTime;
                completed++;
            }
        }
    }

    // 8. GANTT CHART DATA
    // Combines consecutive time units of the same process into one block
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
