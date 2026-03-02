import java.util.Arrays;
import java.util.List;

public class UniqueFourDigitCaller {
    public static void main(String[] args) {
        UniqueFourDigitGenerator generator = new UniqueFourDigitGenerator();
        List<Integer> excludeList = Arrays.asList(1551, 1600, 1700, 1800); // example exclude list
        int result = generator.generateSingleUniqueFourDigit(1551, 1999, excludeList);
        System.out.println("Generated 4-digit number: " + result);
    }
}
