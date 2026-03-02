import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;

public class UniqueFourDigitGenerator {
    /**
     * Returns a list of unique 4-digit numbers within the given range [start, end],
     * excluding any numbers in the excludeList. Each number appears only once.
     */
    public static List<Integer> getUniqueFourDigitNumbers(int start, int end, List<Integer> excludeList) {
        List<Integer> result = new ArrayList<>();
        int lower = Math.max(1551, start);
        int upper = Math.min(1999, end);
        for (int i = lower; i <= upper; i++) {
            if (excludeList == null || !excludeList.contains(i)) {
                result.add(i);
            }
        }
        return result;
    }

    /**
     * Returns a single unique 4-digit number within the range [1551, 1999],
     * excluding the numbers in the excludeList.
     * If no valid number is available, returns -1.
     */
    public int generateSingleUniqueFourDigit(int start, int end, List<Integer> excludeList) {
        HashSet<Integer> excludeSet = new HashSet<>(excludeList);
        int count = end - start + 1 - excludeSet.size();
        if (count <= 0) return -1;

        Random rand = new Random();
        int candidate;
        do {
            candidate = rand.nextInt(end - start + 1) + start;
        } while (excludeSet.contains(candidate));

        return candidate;
    }
}
