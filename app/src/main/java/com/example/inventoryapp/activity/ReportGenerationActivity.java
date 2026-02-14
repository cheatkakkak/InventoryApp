package com.example.inventoryapp.activity;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.FileProvider;

import com.example.inventoryapp.R;
import com.example.inventoryapp.dao.ProductDao;
import com.example.inventoryapp.dao.TransactionDao;
import com.example.inventoryapp.model.Product;
import com.example.inventoryapp.model.Transaction;
import com.example.inventoryapp.utils.CsvExporter;
import com.example.inventoryapp.utils.PdfGenerator;

import java.io.File;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ReportGenerationActivity extends AppCompatActivity {

    private static final String TAG = "ReportGenActivity";

    private Spinner spinnerReportType;
    private TextView tvDateRange;
    private Button btnSelectDateRange, btnGenerate, btnExport, btnShare;
    private ProgressBar progressBar;
    private ProductDao productDao;
    private TransactionDao transactionDao;

    private Date startDate, endDate;
    private List<Product> productsForExport;
    private List<Transaction> transactionsForExport;
    private String generatedPdfPath, generatedCsvPath;

    private final SimpleDateFormat displayFormat = new SimpleDateFormat("dd/MM/yyyy", Locale.getDefault());

    private final ExecutorService executorService = Executors.newSingleThreadExecutor();
    private final Handler mainHandler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_report_generation);

        initViews();
        initData();
        setupReportTypeSpinner();
        setClickListeners();
    }

    private void initViews() {
        spinnerReportType = findViewById(R.id.spinnerReportType);
        tvDateRange = findViewById(R.id.tvDateRange);
        btnSelectDateRange = findViewById(R.id.btnSelectDateRange);
        btnGenerate = findViewById(R.id.btnGenerate);
        btnExport = findViewById(R.id.btnExport);
        btnShare = findViewById(R.id.btnShare);
        progressBar = findViewById(R.id.progressBar);

        btnExport.setEnabled(false);
        btnShare.setEnabled(false);
    }

    private void initData() {
        productDao = new ProductDao(this);
        productDao.open();
        transactionDao = new TransactionDao(this);
        transactionDao.open();

        Calendar calendar = Calendar.getInstance();
        endDate = calendar.getTime();
        calendar.add(Calendar.DAY_OF_MONTH, -30);
        startDate = calendar.getTime();
        updateDateRangeDisplay();
    }

    private void setupReportTypeSpinner() {
        String[] reportTypes = {"Inventory Report", "Transaction Report", "Low Stock Report", "Stock Value Report"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, reportTypes);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerReportType.setAdapter(adapter);

        spinnerReportType.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                boolean isTransactionReport = (position == 1);
                btnSelectDateRange.setVisibility(isTransactionReport ? View.VISIBLE : View.GONE);
                tvDateRange.setVisibility(isTransactionReport ? View.VISIBLE : View.GONE);
                btnExport.setEnabled(false);
                btnShare.setEnabled(false);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void setClickListeners() {
        btnSelectDateRange.setOnClickListener(v -> showDateRangeDialog());
        btnGenerate.setOnClickListener(v -> generateReportLogic());
        btnExport.setOnClickListener(v -> exportReportLogic());
        btnShare.setOnClickListener(v -> shareReport());
    }

    private void generateReportLogic() {
        int selectedPosition = spinnerReportType.getSelectedItemPosition();
        progressBar.setVisibility(View.VISIBLE);

        executorService.execute(() -> {
            boolean success = false;
            try {
                switch (selectedPosition) {
                    case 0:
                        productsForExport = productDao.getAllProducts();
                        break;
                    case 1:
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault());
                        String startStr = sdf.format(startDate) + " 00:00:00";
                        String endStr = sdf.format(endDate) + " 23:59:59";
                        transactionsForExport = transactionDao.getTransactionsByDateRange(startStr, endStr);
                        break;
                    case 2:
                        productsForExport = productDao.getLowStockProducts();
                        break;
                    case 3:
                        productsForExport = productDao.getAllProducts();
                        Collections.sort(productsForExport, (p1, p2) ->
                                Double.compare(p2.getPrice() * p2.getQuantity(), p1.getPrice() * p1.getQuantity()));
                        break;
                }
                success = true;
            } catch (Exception e) {
                Log.e(TAG, "Error generating report data", e);
            }

            boolean finalSuccess = success;
            mainHandler.post(() -> {
                progressBar.setVisibility(View.GONE);
                if (finalSuccess) {
                    btnExport.setEnabled(true);
                    Toast.makeText(this, getString(R.string.data_ready_for_export), Toast.LENGTH_SHORT).show();
                } else {
                    Toast.makeText(this, getString(R.string.error_preparing_data), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void exportReportLogic() {
        int selectedPosition = spinnerReportType.getSelectedItemPosition();
        progressBar.setVisibility(View.VISIBLE);

        executorService.execute(() -> {
            boolean success = false;
            try {
                String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
                String fileNameBase = spinnerReportType.getSelectedItem().toString().replace(" ", "_") + "_" + timestamp;

                switch (selectedPosition) {
                    case 0: case 2:
                        generatedPdfPath = PdfGenerator.generateInventoryReport(this, productsForExport, fileNameBase + ".pdf");
                        generatedCsvPath = CsvExporter.exportProductsToCsv(this, productsForExport, fileNameBase + ".csv");
                        break;
                    case 1:
                        generatedPdfPath = PdfGenerator.generateTransactionReport(this, transactionsForExport, startDate, endDate, fileNameBase + ".pdf");
                        generatedCsvPath = CsvExporter.exportTransactionsToCsv(this, transactionsForExport, fileNameBase + ".csv");
                        break;
                    case 3:
                        generatedPdfPath = PdfGenerator.generateStockValueReport(this, productsForExport, fileNameBase + ".pdf");
                        generatedCsvPath = CsvExporter.exportStockValueToCsv(this, productsForExport, fileNameBase + ".csv");
                        break;
                }
                success = (generatedPdfPath != null && generatedCsvPath != null);
            } catch (Exception e) {
                Log.e(TAG, "Error exporting report", e);
            }

            boolean finalSuccess = success;
            mainHandler.post(() -> {
                progressBar.setVisibility(View.GONE);
                if (finalSuccess) {
                    btnShare.setEnabled(true);
                    Toast.makeText(this, getString(R.string.files_saved_successfully), Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(this, getString(R.string.export_failed), Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void updateDateRangeDisplay() {
        if (startDate != null && endDate != null) {
            tvDateRange.setText(getString(R.string.date_range_display, displayFormat.format(startDate), displayFormat.format(endDate)));
        }
    }

    private void showDateRangeDialog() {
        Toast.makeText(this, getString(R.string.opening_date_picker), Toast.LENGTH_SHORT).show();
    }

    private void shareReport() {
        if (generatedPdfPath == null || generatedCsvPath == null) {
            Toast.makeText(this, getString(R.string.export_report_first), Toast.LENGTH_SHORT).show();
            return;
        }

        try {
            File pdfFile = new File(generatedPdfPath);
            File csvFile = new File(generatedCsvPath);

            Uri pdfUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", pdfFile);
            Uri csvUri = FileProvider.getUriForFile(this, getPackageName() + ".provider", csvFile);

            Intent intent = new Intent(Intent.ACTION_SEND_MULTIPLE);
            intent.setType("application/octet-stream");

            ArrayList<Uri> uris = new ArrayList<>();
            uris.add(pdfUri);
            uris.add(csvUri);

            intent.putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris);
            intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);

            startActivity(Intent.createChooser(intent, "Share Files via"));
        } catch (Exception e) {
            Log.e(TAG, "Sharing failed", e);
            Toast.makeText(this, getString(R.string.sharing_failed, e.getMessage()), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        executorService.shutdownNow();
        if (productDao != null) productDao.close();
        if (transactionDao != null) transactionDao.close();
    }
}
