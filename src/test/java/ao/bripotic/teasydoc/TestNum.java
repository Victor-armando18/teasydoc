package ao.bripotic.teasydoc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

public class TestNum {

    public static void main(String[] args) {
        float a = 0.1f, b = 0.2f, c = a + b;
        System.out.println("Resultado de " + a + " + " + b + " = " + c + " (float)");

        double a1 = 0.1d, b1 = 0.2d, c1 = a1 + b1;
        System.out.println("Resultado de " + a1 + " + " + b1 + " = " + c1 + " (double)");

        BigDecimal a2 = BigDecimal.valueOf(0.1);
        BigDecimal b2 = BigDecimal.valueOf(0.2);
        BigDecimal c2 = a2.add(b2);
        System.out.println("Resultado de " + a2 + " + " + b2 + " = " + c2 + " (BigDecimal)");

        int num = 5;

        String x = switch (num) {
            case 4 -> "ok";
            default -> "Five";
        };

        System.out.println(x);

        x = switch (num) {
            case 4:
                yield "ok";
            default:
                yield "Five";
        };

        System.out.println(x);


        int[] numbers = new int[]{1, 3, 4, 6, 5};
        System.out.println(numbers[numbers.length-1]);

        int init = 0, end =2;
        int[] sublist = new int[end];

        for (;init < end;) {
            sublist[init] = numbers[init];
            init++;
        }

        System.out.println(Arrays.toString(sublist));
    }
}