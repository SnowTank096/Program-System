import javafx.animation.Timeline;
import javafx.animation.KeyFrame;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.util.Duration;

import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Scanner;
import java.util.Stack;
import java.time.LocalTime;

public class MainProgram extends Application {
    public static Text outputText =  new Text();
    public static String programRunning = "commands";
    public static TextArea inputArea = new TextArea();
    public static TextFlow outputArea = new TextFlow(outputText);
    private static Timeline animation1 = new Timeline();
    @Override
    public void start(Stage stage1) throws Exception {
        TerminalController controller = new TerminalController();
        controller.initialize();
        outputArea.getStyleClass().add("outputArea");

        outputArea.setVisible(false);
        outputArea.setManaged(false);
        outputArea.setPadding(new Insets(0,0,0,20));
        outputText.getStyleClass().add("outputText");
        inputArea.getStyleClass().add("inputArea");
        inputArea.setWrapText(true);

        VBox terminalLayout = new VBox(outputArea,inputArea);
        VBox.setVgrow(inputArea, Priority.ALWAYS);

        Scene scene1 = new Scene(terminalLayout, 2040, 1080);
        String cssPath = getClass().getResource("style.css").toExternalForm();

        scene1.getStylesheets().add(cssPath);
        stage1.setScene(scene1);
        stage1.show();
    }
    public static void main(String[] args) {
        launch(args);
    }

    public static void displayText(String text)
    {
        animation1.stop();
        animation1.getKeyFrames().clear();
        inputArea.clear();
        Duration delay = Duration.millis((double) 1000/text.length());
        for(int i = 0; i < text.length(); i++)
        {
            final int index = i;
            KeyFrame frame = new KeyFrame(
                    delay.multiply(index + 1),
                    e -> outputText.setText(outputText.getText() + text.charAt(index))

            );
            animation1.getKeyFrames().add(frame);
        }
        animation1.play();
    }

    public static void commands(String text)
    {
        text = text.toLowerCase();

        if (text.equals("help"))
        {
            displayText("Valid commands include:\nhelp\nmath");
        } else if (text.equals("math"))
        {
            programRunning = "math";
            displayText("Please enter the equation:");
        } else if (text.equals("clock"))
        {
            DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm:ss a");
            String date = ""+LocalDate.now();
            String time = LocalTime.now().format(timeFormat);
            displayText("Today's date is "+date+"\nIt is currently "+time);
        } else
        {
            displayText("Please enter a valid command or type help for valid commands.");
        }

    }
    public static class TerminalController {
        public void initialize() {
            inputArea.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    event.consume();
                    if (programRunning.equals("commands")) {
                        commands(inputArea.getText().trim());
                    } else if (programRunning.equals("math")) {
                        if (inputArea.getText().trim().equalsIgnoreCase("quit"))
                        {
                            programRunning = "commands";
                            displayText("Ended Program");
                        } else
                        {
                            Calculator.math(inputArea.getText().trim());
                        }
                    }
                    inputArea.clear();
                    outputArea.setVisible(true);
                    outputArea.setManaged(true);
                    outputText.setText("");
                }
            });
        }
    }
    public static class Calculator {

        public static void math(String input)
        {

            Stack<Double> values = new Stack<>();
            Stack<Character> ops = new Stack<>();

            //Defining the format for decimals to erase the .0 at the end of doubles
            DecimalFormat df = new DecimalFormat("0.#######");
            // For loop goes through each character and either assigns them to an operator stack, and value stack, and checks for PEMDAS for if it should do and early calculation
            for ( int i = 0; i < input.length(); i++)
            {
                char char1 = input.charAt(i);
                if (char1 == ' ') continue;
                if (Character.isDigit(char1))
                {
                    double num = 0;
                    while(i < input.length() && Character.isDigit(input.charAt(i))) // adds groups of numbers together after they were separated into chars
                    {
                        num = num * 10 + (input.charAt(i) - '0');
                        i++;
                    }
                    values.push(num);
                    i--;
                } else if (char1 == '(')
                {
                    ops.push(char1);
                } else if (char1 == ')') //does an early calculation when parenthesis are present to follow PEMDAS
                {
                    while(ops.peek() != '(')
                    {
                        values.push(calculate(ops.pop(),values.pop(),values.pop()));
                    }
                    ops.pop();
                } else if (char1 == '+' || char1 == '-' || char1 == '*' || char1 == '/' || char1 == '%' || char1 == '^')
                {
                    while(!ops.isEmpty() && calcOp(char1, ops.peek())) //checks if the ops stack is empty and if this operation should be calculated first due to PEMDAS
                    {
                            values.push(calculate(ops.pop(), values.pop(), values.pop()));
                    }
                    ops.push(char1);
                } else {
                    displayText("Please enter a valid equation.");
                }
            }

            while(!ops.isEmpty()) // does the remaining calculations in the ops stack
            {
                values.push(calculate(ops.pop(), values.pop(), values.pop()));
            }

            displayText("Answer: "+df.format(values.pop()));
        }

        public static double calculate(char op, double val2, double val1) //calculation method
        {
            return switch (op) {
                case '+' -> val1 + val2;
                case '-' -> val1 - val2;
                case '*' -> val1 * val2;
                case '/' -> val1 / val2;
                case '%' -> val1 % val2;
                case '^' -> Math.pow(val1,val2);
                default -> 0;
            };
        }

        public static boolean calcOp(char op1, char op2)
        {
            if (op2 == '(' || op2 == ')') return false;
            return ((op1 != '*' && op1 != '/') || (op2 != '+' && op2 != '-')) && ((op1 != '^') || (op2 != '*' && op2 != '/')); // returns true if plus/minus is before mod/times/divide or if mod/times/divide is before and exponent. If the operations order follows PEMDAS it returns false
        }

    }

}