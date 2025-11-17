package com.example.mipt5;

import android.os.AsyncTask;
import android.util.Log;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.List;

/**
 * AsyncTask to download XML from the web and parse it.
 * Note: AsyncTask is simple for learning purposes.
 */
public class DataLoader extends AsyncTask<String, Void, List<CurrencyRate>> {
    private static final String TAG = "DataLoader";
    public interface Callback {
        void onResult(List<CurrencyRate> rates);
        void onError(Exception e);
    }

    private Callback callback;

    public DataLoader(Callback callback) {
        this.callback = callback;
        Log.d(TAG, "DataLoader() constructed");
    }

    @Override
    protected List<CurrencyRate> doInBackground(String... urls) {
        Log.d(TAG, "doInBackground() called");
        HttpURLConnection connection = null;
        InputStream stream = null;
        try {
            String urlString = urls[0];
            URL url = new URL(urlString);
            connection = (HttpURLConnection) url.openConnection();
            connection.setConnectTimeout(8000);
            connection.setReadTimeout(8000);
            connection.setRequestMethod("GET");
            connection.connect();

            int response = connection.getResponseCode();
            Log.d(TAG, "HTTP response code = " + response);
            if (response != HttpURLConnection.HTTP_OK) {
                throw new Exception("HTTP error code: " + response);
            }
            stream = connection.getInputStream();
            return Parser.parseEcbXml(stream);

        } catch (Exception e) {
            Log.e(TAG, "doInBackground() error", e);
            if (callback != null) callback.onError(e);
            return null;
        } finally {
            try {
                if (stream != null) stream.close();
            } catch (Exception e) {
                Log.e(TAG, "Error closing stream", e);
            }
            if (connection != null) connection.disconnect();
        }
    }

    @Override
    protected void onPostExecute(List<CurrencyRate> currencyRates) {
        Log.d(TAG, "onPostExecute() called");
        if (currencyRates != null) {
            if (callback != null) callback.onResult(currencyRates);
        } else {
            // error already reported in doInBackground
            Log.d(TAG, "onPostExecute() - currencyRates null");
        }
    }
}
