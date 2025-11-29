package com.overdevx.quizout;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import android.content.Intent;
import java.text.DecimalFormat;

public class MainActivity extends AppCompatActivity {

    private EditText editTextOldPrice, editTextNewPrice;
    private AppCompatButton btnCompare, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textTrendResult;
    private String resultText = "";

    DecimalFormat percentFormat = new DecimalFormat("#,##0.00");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextOldPrice = findViewById(R.id.editTextOldPrice);
        editTextNewPrice = findViewById(R.id.editTextNewPrice);
        btnCompare = findViewById(R.id.btnCompareTrend);
        btnCopy = findViewById(R.id.btnCopyTrendCheck);
        btnShare = findViewById(R.id.btnShareTrendCheck);
        btnReset = findViewById(R.id.btnResetTrendCheck);
        resultCard = findViewById(R.id.resultCardTrendCheck);
        textTrendResult = findViewById(R.id.textTrendResult);

        resultCard.setVisibility(View.VISIBLE);
        textTrendResult.setText("Trend & % change will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCompare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                checkTrend();
            }
        });

        btnCopy.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                copyResult();
            }
        });

        btnShare.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                shareResult();
            }
        });

        btnReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetFields();
            }
        });
    }

    private void checkTrend() {
        String oldStr = editTextOldPrice.getText().toString().trim();
        String newStr = editTextNewPrice.getText().toString().trim();

        if (oldStr.isEmpty() || newStr.isEmpty()) {
            Toast.makeText(this, "Enter both old and new prices.", Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            double oldPrice = Double.parseDouble(oldStr);
            double newPrice = Double.parseDouble(newStr);

            if (oldPrice < 0 || newPrice < 0) {
                Toast.makeText(this, "Prices must be non-negative.", Toast.LENGTH_SHORT).show();
                return;
            }
            if (oldPrice == 0) {
                Toast.makeText(this, "Old price must be greater than 0.", Toast.LENGTH_SHORT).show();
                return;
            }

            double percentChange = ((newPrice - oldPrice) / oldPrice) * 100.0;
            String trendArrow;
            if (percentChange > 0.0) {
                trendArrow = "↑";
            } else if (percentChange < 0.0) {
                trendArrow = "↓";
            } else {
                trendArrow = "→";
            }

            resultText = "Trend: " + trendArrow +
                    "\nChange: " + percentFormat.format(percentChange) + "%";
            textTrendResult.setText(resultText);

            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            // Do not clear input on calculate
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Enter valid numbers.", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("TrendCheck Result", resultText);
        clipboard.setPrimaryClip(clip);
        Toast.makeText(this, "Copied!", Toast.LENGTH_SHORT).show();
    }

    private void shareResult() {
        if (resultText.isEmpty()) return;
        Intent shareIntent = new Intent(Intent.ACTION_SEND);
        shareIntent.setType("text/plain");
        shareIntent.putExtra(Intent.EXTRA_TEXT, resultText);
        startActivity(Intent.createChooser(shareIntent, "Share Result"));
    }

    private void resetFields() {
        editTextOldPrice.setText("");
        editTextNewPrice.setText("");
        resultText = "";
        textTrendResult.setText("Trend & % change will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}