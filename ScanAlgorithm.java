import java.util.Collections;
import java.util.List;
import java.util.Vector;

public class ScanAlgorithm {

    public static class Result {
        public final List<Integer> sequence;
        public final int totalMovement;

        public Result(List<Integer> sequence, int totalMovement) {
            this.sequence = sequence;
            this.totalMovement = totalMovement;
        }
    }

    // GeeksforGeeks SCAN implementation
    public static Result calculate(List<Integer> requests, int initialHead, int diskSize, String direction) {
        int seek_count = 0;
        int distance, cur_track;
        int head = initialHead;

        Vector<Integer> left = new Vector<>();
        Vector<Integer> right = new Vector<>();
        Vector<Integer> seek_sequence = new Vector<>();

        seek_sequence.add(initialHead);

        // Appending end values which have to be visited before reversing the direction
        if (direction.equals("left")) {
            left.add(0);
        } else if (direction.equals("right")) {
            right.add(diskSize - 1);
        }

        for (int i = 0; i < requests.size(); i++) {
            int req = requests.get(i);
            if (req < head) {
                left.add(req);
            }
            if (req > head) {
                right.add(req);
            }
        }

        // Sorting left and right vectors
        Collections.sort(left);
        Collections.sort(right);

        // Run the while loop two times, one by one scanning right and left of the head
        int run = 2;
        while (run-- > 0) {
            if (direction.equals("left")) {
                for (int i = left.size() - 1; i >= 0; i--) {
                    cur_track = left.get(i);
                    seek_sequence.add(cur_track);
                    distance = Math.abs(cur_track - head);
                    seek_count += distance;
                    head = cur_track;
                }
                direction = "right";
            } else if (direction.equals("right")) {
                for (int i = 0; i < right.size(); i++) {
                    cur_track = right.get(i);
                    seek_sequence.add(cur_track);
                    distance = Math.abs(cur_track - head);
                    seek_count += distance;
                    head = cur_track;
                }
                direction = "left";
            }
        }

        return new Result(seek_sequence, seek_count);
    }


}
