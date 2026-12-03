import java.lang.reflect.Field;
import java.util.Scanner;

public class ReflectionStringDemo {

    public static void mutateString(String target, String newValue) throws Exception {
        Field valueField = String.class.getDeclaredField("value");
        valueField.setAccessible(true);

        Object internalArray = valueField.get(target);

        if (internalArray instanceof char[]) {
            valueField.set(target, newValue.toCharArray());
        } else if (internalArray instanceof byte[]) {
            Field coderField = String.class.getDeclaredField("coder");
            coderField.setAccessible(true);

            byte[] newBytes = (byte[]) valueField.get(newValue);
            byte newCoder = coderField.getByte(newValue);

            valueField.set(target, newBytes);
            coderField.setByte(target, newCoder);
        }
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        try {
            System.out.println("=== Task 10.1: String Mutation via Reflection ===");

            String literalStr = "Hello, Java!";
            System.out.println("\n[1] String Literal:");
            System.out.println("Before mutation : " + literalStr);

            mutateString(literalStr, "Hacked Literal!");
            System.out.println("After mutation  : " + literalStr);
            System.out.println("Literal check   : " + "Hello, Java!");

            System.out.print("\n[2] Enter initial string from keyboard: ");
            String inputStr = scanner.nextLine();

            System.out.print("Enter replacement string: ");
            String replacementStr = scanner.nextLine();

            System.out.println("Before mutation : " + inputStr);
            mutateString(inputStr, replacementStr);
            System.out.println("After mutation  : " + inputStr);

        } catch (Exception e) {
            System.err.println("\nReflection error: " + e.getMessage());
            System.err.println("Tip: Run with JVM flag: --add-opens java.base/java.lang=ALL-UNNAMED");
            e.printStackTrace();
        } finally {
            scanner.close();
        }
    }
}