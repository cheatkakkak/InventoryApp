package com.example.inventoryapp.activity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.inventoryapp.R;
import com.journeyapps.barcodescanner.ScanContract;
import com.journeyapps.barcodescanner.ScanOptions;

public class BarcodeScannerActivity extends AppCompatActivity {

    private static final String SCANNED_BARCODE_KEY = "SCANNED_BARCODE";
    private TextView tvBarcodeResult;
    private Button btnUseBarcode;
    private String scannedBarcode;

    private final ActivityResultLauncher<ScanOptions> barcodeLauncher = registerForActivityResult(new ScanContract(),
            result -> {
                if (result.getContents() != null) {
                    scannedBarcode = result.getContents();
                    updateUI();
                } else {
                    Toast.makeText(this, getString(R.string.scan_cancelled), Toast.LENGTH_SHORT).show();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_barcode_scanner);

        initViews();
        setClickListeners();

        if (savedInstanceState != null) {
            scannedBarcode = savedInstanceState.getString(SCANNED_BARCODE_KEY);
        }

        updateUI();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putString(SCANNED_BARCODE_KEY, scannedBarcode);
    }

    private void initViews() {
        tvBarcodeResult = findViewById(R.id.tvBarcodeResult);
        btnUseBarcode = findViewById(R.id.btnUseBarcode);
    }

    private void setClickListeners() {
        findViewById(R.id.btnScan).setOnClickListener(v -> startBarcodeScanner());
        btnUseBarcode.setOnClickListener(v -> useBarcode());
        findViewById(R.id.btnCancel).setOnClickListener(v -> finish());
    }

    private void startBarcodeScanner() {
        ScanOptions options = new ScanOptions();
        options.setDesiredBarcodeFormats(ScanOptions.ALL_CODE_TYPES);
        options.setPrompt("Scan a barcode");
        options.setCameraId(0);
        options.setBeepEnabled(true);
        options.setBarcodeImageEnabled(true);
        options.setOrientationLocked(false);
        barcodeLauncher.launch(options);
    }

    private void useBarcode() {
        if (scannedBarcode != null && !scannedBarcode.isEmpty()) {
            Intent resultIntent = new Intent();
            resultIntent.putExtra("BARCODE", scannedBarcode);
            setResult(RESULT_OK, resultIntent);
            finish();
        }
    }

    private void updateUI() {
        if (scannedBarcode != null && !scannedBarcode.isEmpty()) {
            tvBarcodeResult.setText(scannedBarcode);
            btnUseBarcode.setEnabled(true);
        } else {
            tvBarcodeResult.setText(R.string.scan_a_barcode_to_begin);
            btnUseBarcode.setEnabled(false);
        }
    }
}
