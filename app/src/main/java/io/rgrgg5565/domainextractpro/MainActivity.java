package io.rgrgg5565.domainextractpro;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;

import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import android.content.Intent;
import android.content.ClipboardManager;
import android.content.ClipData;
import android.content.Context;
import java.net.URL;
import java.net.MalformedURLException;

public class MainActivity extends AppCompatActivity {

    private EditText editTextUrl, editTextMode;
    private AppCompatButton btnCalculate, btnCopy, btnShare, btnReset;
    private CardView resultCard;
    private TextView textResult;
    private String resultText = "";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        editTextUrl = findViewById(R.id.editTextUrl);
        editTextMode = findViewById(R.id.editTextMode);
        btnCalculate = findViewById(R.id.btnCalculate);
        btnCopy = findViewById(R.id.btnCopy);
        btnShare = findViewById(R.id.btnShare);
        btnReset = findViewById(R.id.btnReset);
        resultCard = findViewById(R.id.resultCard);
        textResult = findViewById(R.id.textResult);

        resultCard.setVisibility(View.VISIBLE);
        textResult.setText("Domain name will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);

        btnCalculate.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                extractDomain();
            }
        });

        btnCopy.setOnClickListener(v -> copyResult());
        btnShare.setOnClickListener(v -> shareResult());
        btnReset.setOnClickListener(v -> resetFields());
    }

    private void extractDomain() {
        String urlStr = editTextUrl.getText().toString().trim();
        String mode = editTextMode.getText().toString().trim().toLowerCase();

        if (urlStr.isEmpty() || mode.isEmpty()) {
            Toast.makeText(this, "Enter URL and mode.", Toast.LENGTH_SHORT).show();
            return;
        }

        if (!mode.equals("simple") && !mode.equals("full")) {
            resultText = "Mode must be 'simple' or 'full'.";
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);
            return;
        }

        try {
            URL url = new URL(urlStr);
            String host = url.getHost();
            String domain;

            if (mode.equals("simple")) {
                String[] parts = host.split("\\.");
                if (parts.length >= 2) {
                    domain = parts[parts.length - 2] + "." + parts[parts.length - 1];
                } else {
                    domain = host;
                }
            } else { // full mode
                domain = host;
            }

            resultText = String.format("Domain: %s", domain);
            textResult.setText(resultText);
            btnCopy.setVisibility(View.VISIBLE);
            btnShare.setVisibility(View.VISIBLE);

        } catch (MalformedURLException e) {
            Toast.makeText(this, "Enter a valid URL!", Toast.LENGTH_SHORT).show();
        }
    }

    private void copyResult() {
        if (resultText.isEmpty()) return;
        ClipboardManager clipboard = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        ClipData clip = ClipData.newPlainText("DomainExtractPro Result", resultText);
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
        editTextUrl.setText("");
        editTextMode.setText("");
        resultText = "";
        textResult.setText("Domain name will appear here.");
        btnCopy.setVisibility(View.GONE);
        btnShare.setVisibility(View.GONE);
    }
}