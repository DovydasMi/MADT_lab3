package com.example.madt_lab3;

import android.os.Bundle;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import android.view.View;
import android.widget.TextView;
import android.widget.Button;

public class MainActivity extends AppCompatActivity {
    private TextView txtDisplay;

    // calculator state
    private double firstNumber = 0.0;
    private double secondNumber = 0.0;
    private String currentOperator = null; // "+", "-", "*", "/"
    private boolean isNewInput = true;     // true when we should start a fresh number on next digit press

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        txtDisplay = findViewById(R.id.textView);

        //Code for buttons --------------------------------------------------------------------------

        //Number buttons 0-9
        View.OnClickListener numberClickListener = v -> {
            Button b = (Button) v;
            appendNumber(b.getText().toString());
        };
        findViewById(R.id.btn0).setOnClickListener(numberClickListener);
        findViewById(R.id.btn1).setOnClickListener(numberClickListener);
        findViewById(R.id.btn2).setOnClickListener(numberClickListener);
        findViewById(R.id.btn3).setOnClickListener(numberClickListener);
        findViewById(R.id.btn4).setOnClickListener(numberClickListener);
        findViewById(R.id.btn5).setOnClickListener(numberClickListener);
        findViewById(R.id.btn6).setOnClickListener(numberClickListener);
        findViewById(R.id.btn7).setOnClickListener(numberClickListener);
        findViewById(R.id.btn8).setOnClickListener(numberClickListener);
        findViewById(R.id.btn9).setOnClickListener(numberClickListener);

        //sqrt, sign change, back, clear, dot, equals buttons
        findViewById(R.id.btnDot).setOnClickListener(v -> appendDot());

        Button btnClear = findViewById(R.id.btnC);
        btnClear.setOnClickListener(v -> clearAll());

        Button btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> backspace());

        Button btnSign = findViewById(R.id.btnSignChange);
        btnSign.setOnClickListener(v -> signChange());

        Button btnSqrt = findViewById(R.id.btnSqrt);
        btnSqrt.setOnClickListener(v -> applySqrt());

        Button btnEqual = findViewById(R.id.btnEqual);
        btnEqual.setOnClickListener(v -> calculateResult());

        //Sign buttons
        Button btnPlus = findViewById(R.id.btnPlus);
        Button btnMultiply = findViewById(R.id.btnMultiply);
        Button btnDivide = findViewById(R.id.btnDivide);
        Button btnMinus = findViewById(R.id.btnMinus);

        btnPlus.setOnClickListener(v -> setOperator("+"));
        btnMultiply.setOnClickListener(v -> setOperator("*"));
        btnDivide.setOnClickListener(v -> setOperator("/"));
        btnMinus.setOnClickListener(v -> setOperator("-"));

        //-------------------------------------------------------------------------------

        txtDisplay.setText("0");
    }

    private void appendNumber(String digit) {
        String current = txtDisplay.getText().toString();

        if (isNewInput || current.equals("0") || endsWithOperator(current)) {
            // Start a new number (unless user typed "0." and adds more digits)
            if (endsWithOperator(current)) {
                // keep single zero
                txtDisplay.setText(current + digit);
            } else {
                txtDisplay.setText(digit);
            }
            isNewInput = false;
        } else {
            txtDisplay.setText(current + digit);
        }
    }

    private boolean endsWithOperator(String text){
        return text.endsWith("+")||text.endsWith("-")||text.endsWith("*")||text.endsWith("/");
    }

    private void appendDot() {
        String current = txtDisplay.getText().toString();

        // find the last operator position
        int opIndex = Math.max(
                current.lastIndexOf("+"),
                Math.max(current.lastIndexOf("-"),
                        Math.max(current.lastIndexOf("*"), current.lastIndexOf("/")))
        );

        // extract the number after the last operator (or whole string if no operator)
        String numberPart = (opIndex == -1) ? current : current.substring(opIndex + 1);

        if (isNewInput || numberPart.isEmpty()) {
            // start a new number with "0."
            txtDisplay.setText(current + "0.");
            isNewInput = false;
            return;
        }

        if (!numberPart.contains(".")) {
            txtDisplay.setText(current + ".");
        }
    }

    private void setOperator(String operator) {
        String displayText = txtDisplay.getText().toString();

        try {
            if (currentOperator != null && !isNewInput) {
                // we have firstNumber and operator and user typed a second number -> evaluate it
                secondNumber = Double.parseDouble(displayText.substring(displayText.lastIndexOf(currentOperator) + 1));
                double result = performCalculation(firstNumber, secondNumber, currentOperator);
                firstNumber = result;
                txtDisplay.setText(formatResult(result) + operator);
            } else {
                // no pending operation: take current display as firstNumber
                firstNumber = Double.parseDouble(displayText);

                txtDisplay.setText(displayText + operator);
            }
        } catch (NumberFormatException e) {
            // invalid number in display -> reset
            txtDisplay.setText(R.string.error);
            currentOperator = null;
            isNewInput = true;
            return;
        }

        currentOperator = operator;
        isNewInput = true; // next digit starts a fresh second number
    }

    private double performCalculation(double a, double b, String op) {
        switch (op) {
            case "+": return a + b;
            case "-": return a - b;
            case "*": return a * b;
            case "/":
                if (b == 0) {
                    // Avoid division by zero; upper-level code should display Error.
                    return Double.NaN;
                }
                return a / b;
            default: return 0;
        }
    }

    private void calculateResult() {
        if (currentOperator == null) {
            return;
        }

        String displayText = txtDisplay.getText().toString();

        try{
            int opIndex = displayText.lastIndexOf(currentOperator);

            if (opIndex == -1 || opIndex == displayText.length() - 1){
                return;
            }

            secondNumber = Double.parseDouble(displayText.substring(opIndex + 1));

            double result = performCalculation(firstNumber, secondNumber, currentOperator);

            if(Double.isNaN(result) || Double.isInfinite(result)){
                txtDisplay.setText(R.string.error);
            }
            else {
                txtDisplay.setText(formatResult(result));

                firstNumber = result;
            }
        }
        catch (NumberFormatException e){
            txtDisplay.setText(R.string.error);
        }

        currentOperator = null;
        isNewInput = true;
    }

    // ---------- Utility features ----------

    private void clearAll() {
        txtDisplay.setText("0");
        firstNumber = 0.0;
        secondNumber = 0.0;
        currentOperator = null;
        isNewInput = true;
    }

    private void backspace() {
        String current = txtDisplay.getText().toString();

        if (current.length() <= 1){
            txtDisplay.setText("0");
            firstNumber = 0.0;
            secondNumber = 0.0;
            currentOperator = null;
            isNewInput = true;
            return;
        }

        char lastChar = current.charAt(current.length() - 1);

        txtDisplay.setText(current.substring(0, current.length() - 1));

        if (lastChar == '+' || lastChar == '-' || lastChar == '*' || lastChar == '/'){
            currentOperator = null;
            isNewInput = false;
        }
    }

    private void signChange() {
        String current = txtDisplay.getText().toString();
        try {
            double value = Double.parseDouble(current);
            value = -value;
            txtDisplay.setText(formatResult(value));
            // keep input mode same (if we were typing, still typing)
        } catch (NumberFormatException e) {
            txtDisplay.setText(R.string.error);
            isNewInput = true;
        }
    }

    private void applySqrt() {
        String current = txtDisplay.getText().toString();
        try {
            double value = Double.parseDouble(current);
            if (value < 0) {
                txtDisplay.setText(R.string.error);
                isNewInput = true;
                return;
            }
            double result = Math.sqrt(value);
            txtDisplay.setText(formatResult(result));
            // treat sqrt result as completed number
            isNewInput = true;
        } catch (NumberFormatException e) {
            txtDisplay.setText(R.string.error);
            isNewInput = true;
        }
    }

    // Format result: avoid ".0" for integer values
    private String formatResult(double val) {
        if (val == (long) val) {
            return String.format("%d", (long) val);
        } else {
            return String.valueOf(val);
        }
    }
}