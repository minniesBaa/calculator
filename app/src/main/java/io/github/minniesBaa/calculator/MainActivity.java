package io.github.minniesBaa.calculator;

import android.app.Activity;
import android.graphics.Color;
import android.graphics.Typeface;
import java.math.BigDecimal;
import android.os.Bundle;
import android.util.Log;
import android.util.TypedValue;
import android.view.View;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;

import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

public class MainActivity extends Activity {

    private final List<Button> gridButtons = new ArrayList<>();
    private static final String[] BUTTON_LABELS = {
            "1", "2", "3",
            "4", "5", "6",
            "7", "8", "9",
            ".", "0", "⌫",
            "+", "-", "*",
            "÷", "…", "=",
            "^", "r", "%"
    };
    private Boolean extraButtons = false;

    private TextView headerText;

    private String Val1 = null;
    private String Val2 = null;
    private Character Operation = null;
    private Boolean reset = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        headerText = findViewById(R.id.headerText);
        GridLayout grid = findViewById(R.id.buttonGrid);
        ScrollView scroll = findViewById(R.id.buttonScroll);

        headerText.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                onHeaderTextPressed();
            }
        });

        for (int i = 0; i < BUTTON_LABELS.length; i++) {
            grid.addView(makeButton(i, BUTTON_LABELS[i]));
        }

        scroll.requestFocus();
    }

    private Button makeButton(int index, String label) {
        Button button = new Button(this);
        button.setText(label);
        button.setTypeface(Typeface.DEFAULT);
        button.setAllCaps(false);
        button.setTextSize(TypedValue.COMPLEX_UNIT_SP, 18);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setPadding(0, 0, 0, 0);
        button.setTextColor(Color.parseColor("#FFFFFF"));

        if (Objects.equals(label, "=")){
            button.setBackgroundColor(Color.parseColor("#588273"));
        } else {
            button.setBackgroundColor(Color.parseColor("#3C3C3C"));
        }

        if (index >= 18){
            button.setVisibility(View.GONE);
            gridButtons.add(button);
        }

        button.setTag(index);

        GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                GridLayout.spec(GridLayout.UNDEFINED),
                GridLayout.spec(GridLayout.UNDEFINED, 1f));
        params.width = 0;
        params.height = dp(44);
        int m = dp(3);
        params.setMargins(m, m, m, m);
        button.setLayoutParams(params);

        button.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int pressedIndex = (int) v.getTag();
                onGridButtonPressed(pressedIndex);
            }
        });

        return button;
    }

    public static String addCommas(String number) {
        if (number == null || number.isEmpty()) {
            return number;
        }

        String sign = "";
        if (number.charAt(0) == '-' || number.charAt(0) == '+') {
            sign = number.substring(0, 1);
            number = number.substring(1);
        }

        int dotIndex = number.indexOf('.');
        String intPart = (dotIndex == -1) ? number : number.substring(0, dotIndex);
        String decPart = (dotIndex == -1) ? "" : number.substring(dotIndex);

        StringBuilder sb = new StringBuilder();
        int count = 0;
        for (int i = intPart.length() - 1; i >= 0; i--) {
            sb.append(intPart.charAt(i));
            count++;
            if (count % 3 == 0 && i > 0) {
                sb.append(',');
            }
        }

        return sign + sb.reverse().toString() + decPart;
    }

    private void drawHeader() {
        if (Val1 != null){
            String ValF1 = addCommas(Val1);
            if (Operation != null){
                if (Val2 != null){
                    String ValF2 = addCommas(Val2);
                    headerText.setText(ValF1 + " " + Operation + " " + ValF2);
                } else {
                    headerText.setText(ValF1 + " " + Operation + " ");
                }
            } else {
                headerText.setText((ValF1));
            }
        } else {
            headerText.setText("");
        }
    }

    private void calculate(){
        if (Val2 == null){return;}
        try {
            BigDecimal Dec1 = new BigDecimal(Val1);
            BigDecimal Dec2 = new BigDecimal(Val2);
            BigDecimal total;
            switch (Operation) {
                case '+':
                    total = Dec1.add(Dec2);
                    break;
                case '*':
                    total = Dec1.multiply(Dec2);
                    break;
                case '÷':
                    total = Dec1.divide(Dec2, 10, RoundingMode.HALF_UP); //shh its an arbitrary limit
                    break;
                case 'r':
                    total = Dec1.remainder(Dec2);
                    break;
                case '^':
                    if (Dec1.compareTo(BigDecimal.valueOf(10000L)) > 0) {
                        Val1 = null;
                        Val2 = null;
                        Operation = null;
                        Toast.makeText(this, "Overflow error", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    total = Dec1.pow(Dec2.intValue());
                    break;
                case '-':
                    total = Dec1.subtract(Dec2);
                    break;
                case '%':
                    total = Dec2.multiply(Dec1.divide(BigDecimal.valueOf(100L), 10, RoundingMode.HALF_UP));
                    break;
                default:
                    throw new RuntimeException("Operation not in switch!");
            }
            if (total.compareTo(BigDecimal.valueOf(1000000000000L)) >= 0) {
                DecimalFormat formatter = new DecimalFormat("0.#####E0");
                Val1 = formatter.format(total);
            } else {
                Val1 = total.stripTrailingZeros().toPlainString();
            }
            Val2 = null;
            Operation = null;
            reset = true;
        } catch (Exception e) {
            Log.e("MainActivity", "Error while calculating: " + e.getMessage());
            Val1 = null;
            Val2 = null;
            Operation = null;
            Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show();
        }
    }

    private void onHeaderTextPressed() {
        Val1 = null;
        Val2 = null;
        Operation = null;
        drawHeader();
    }
    private void onGridButtonPressed(int index) {
        String label = BUTTON_LABELS[index];

        switch (label) {
            case "=":
                calculate();
                break;
            case "⌫":
                if (Val1 == null){break;}
                else if (Operation == null){Val1 = Val1.substring(0, Val1.length() - 1);}
                else if (Val2 == null){Operation = null;}
                else {Val2 = Val2.substring(0, Val2.length() - 1);}
                if (Val1 != null && Val1.isEmpty()){Val1 = null;}
                if (Val2 != null && Val2.isEmpty()){Val2 = null;}
                break;
            case "-":
                reset = false;
                if (Val1 == null){Val1 = "-";}
                else if (Val2 == null && Operation != null){Val2 = "-";}
                else if (Val1 != null && Operation == null){Operation = '-';}
                break;
            case "+":
            case "*":
            case "÷":
            case "r":
            case "%":
            case "^":
                if (Objects.equals(Val2, "-")){
                    Val2 = null;
                    Operation = label.charAt(0);
                    break;
                }
                if (Val2 != null){
                    calculate();
                }
                reset = false;
                if (Val1 != null){
                    Operation = label.charAt(0);
                }
                break;
            case "…":
                if (extraButtons){
                    for (Button b : gridButtons) {
                        b.setVisibility(View.GONE);
                    }
                } else {
                    for (Button b : gridButtons) {
                        b.setVisibility(View.VISIBLE);
                    }
                }
                extraButtons = !extraButtons;
                break;
            default:
                if (reset){Val1 = null; reset = false;}
                if (Operation == null){
                    if (label.equals(".") && Val1 != null && Val1.contains(".")){break;}
                    if (Val1 == null){Val1 = "";}
                    Val1 += label;
                } else {
                    if (label.equals(".") && Val2 != null && Val2.contains(".")){break;}
                    if (Val2 == null){Val2 = "";}
                    Val2 += label;
                }
                break;
        }
        drawHeader();
    }

    private int dp(int value) {
        return Math.round(TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, value, getResources().getDisplayMetrics()));
    }
}