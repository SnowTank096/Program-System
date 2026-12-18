
import java.util.Arrays;
import java.util.Scanner;

public class LLM
{

    Scanner scanner = new Scanner(System.in);
    private static final String input = "Alek";

    public static void main(String[] args) {

        char [] dict = {
                '\n', ' ', '!', '$', '&', '\'', ',', '-', '.', '3', ':', ';', '?',
                'A', 'B', 'C', 'D', 'E', 'F', 'G', 'H', 'I', 'J', 'K', 'L', 'M',
                'N', 'O', 'P', 'Q', 'R', 'S', 'T', 'U', 'V', 'W', 'X', 'Y', 'Z',
                'a', 'b', 'c', 'd', 'e', 'f', 'g', 'h', 'i', 'j', 'k', 'l', 'm',
                'n', 'o', 'p', 'q', 'r', 's', 't', 'u', 'v', 'w', 'x', 'y', 'z'
        };

        int [] intArray = encode(input,dict);

        System.out.println(Arrays.toString(intArray));
        System.out.println(decode(intArray,dict));
    }

    public static int[] encode(String string, char[] dict)
    {
        char [] chars = new char[input.length()];
        string.getChars(0,input.length(),chars,0);

        int[] array = new int[input.length()];
        for (int i = 0; i < input.length(); i++)
        {
            char c = chars[i];
            array[i] = Arrays.binarySearch(dict,c);
        }
        return array;
    }

    public static String decode(int[] array, char[] dict)
    {
        String output = "";
        for( int i: array)
        {
            output = output + dict[i];
        }
        return output;
    }

}
