package com.example.mipt5;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.text.TextUtils;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainActivity extends AppCompatActivity implements DataLoader.Callback {
    private static final String TAG = "MainActivity";
    private static final String ECB_DAILY_URL = "https://www.ecb.europa.eu/stats/eurofxref/eurofxref-daily.xml";

    private EditText edtFilter;
    private Button btnRefresh;
    private TextView txtStatus;
    private ListView listView;

    private RateArrayAdapter adapter;
    private List<CurrencyRate> allRates = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Log.d(TAG, "onCreate() called");
        setContentView(R.layout.activity_main);

        edtFilter = findViewById(R.id.edtFilter);
        btnRefresh = findViewById(R.id.btnRefresh);
        txtStatus = findViewById(R.id.txtStatus);
        listView = findViewById(R.id.listRates);

        adapter = new RateArrayAdapter(this, R.layout.list_item_rate, new ArrayList<>());
        listView.setAdapter(adapter);

        btnRefresh.setOnClickListener(v -> {
            Log.d(TAG, "btnRefresh clicked");
            loadRates();
        });

        // filter live when user types (simple)
        edtFilter.addTextChangedListener(new android.text.TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void afterTextChanged(android.text.Editable s) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                Log.d(TAG, "filter text changed: " + s);
                applyFilter(s == null ? "" : s.toString());
            }
        });

        // initial load
        loadRates();
    }

    private void loadRates() {
        Log.d(TAG, "loadRates() called");
        txtStatus.setText(getString(R.string.loading));
        txtStatus.setVisibility(View.VISIBLE);
        btnRefresh.setEnabled(false);
        // DataLoader will call back on UI thread
        new DataLoader(this).execute(ECB_DAILY_URL);
    }

    @Override
    public void onResult(List<CurrencyRate> rates) {
        Log.d(TAG, "onResult() called with " + (rates == null ? "null" : rates.size() + " items"));
        runOnUiThread(() -> {
            btnRefresh.setEnabled(true);
            txtStatus.setVisibility(View.GONE);
            if (rates == null) {
                txtStatus.setText(getString(R.string.load_failed));
                txtStatus.setVisibility(View.VISIBLE);
                return;
            }
            allRates.clear();
            allRates.addAll(rates);
            applyFilter(edtFilter.getText().toString());
        });
    }

    @Override
    public void onError(Exception e) {
        Log.e(TAG, "onError() called", e);
        runOnUiThread(() -> {
            btnRefresh.setEnabled(true);
            txtStatus.setText(getString(R.string.load_failed));
            txtStatus.setVisibility(View.VISIBLE);
        });
    }

    private void applyFilter(String filter) {
        Log.d(TAG, "applyFilter() called with filter=" + filter);
        adapter.clear();
        if (TextUtils.isEmpty(filter)) {
            adapter.addAll(allRates);
        } else {
            String codeFilter = filter.trim().toUpperCase(Locale.ROOT);
            List<CurrencyRate> filtered = new ArrayList<>();
            for (CurrencyRate r : allRates) {
                if (r.getCode().toUpperCase(Locale.ROOT).contains(codeFilter)) {
                    filtered.add(r);
                }
            }
            adapter.addAll(filtered);
        }
        adapter.notifyDataSetChanged();
    }
}
