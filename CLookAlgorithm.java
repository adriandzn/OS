import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class CLookAlgorithm {

    public static class Result {
        public final List<Integer> order;
        public final long movement;
        public final String stepDetails;

        public Result(List<Integer> order, long movement, String stepDetails) {
            this.order = order;
            this.movement = movement;
            this.stepDetails = stepDetails;
        }
    }

    public static Result calculate(List<Integer> requests, int head, String direction) {
        // Separate requests based on the initial head position
        List<Integer> left = new ArrayList<>();
        List<Integer> right = new ArrayList<>();
        for (int request : requests) {
            if (request < head) {
                left.add(request);
            } else if (request > head) {
                right.add(request);
            } else {
                right.add(request);
            }
        }
        
        // Sort the requests then create the order of requests
        Collections.sort(left);
        Collections.sort(right);
        List<Integer> order = new ArrayList<>();
        order.add(head);
        if ("Upwards".equals(direction)) {
            order.addAll(right);
            order.addAll(left);
        } else {
            Collections.sort(left, Collections.reverseOrder());
            Collections.sort(right, Collections.reverseOrder());
            order.addAll(left);
            order.addAll(right);
        }
        
        // Calculate total head movement
        long movement = 0;
        for (int i = 1; i < order.size(); i++) {
            movement += Math.abs(order.get(i) - order.get(i - 1));
        }
        // Display order of serivce
        
        // Head movement for each step
        StringBuilder stepDetails = new StringBuilder();
        for (int i = 1; i < order.size(); i++) {
            int from = order.get(i - 1);
            int to = order.get(i);
            int distance = Math.abs(to - from);
            stepDetails.append(String.format("Step %d: %d → %d = %d ms%n", i, from, to, distance));
        }
        stepDetails.append(String.format("Total movement: %d ms", movement));
        return new Result(order, movement, stepDetails.toString());
    }
}
