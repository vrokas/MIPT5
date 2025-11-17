package com.example.mipt5;

import android.content.Context;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import java.util.List;

public class RateArrayAdapter extends ArrayAdapter<CurrencyRate> {
    private static final String TAG = "RateArrayAdapter";
    private int resourceId;

    public RateArrayAdapter(Context context, int resource, List<CurrencyRate> items) {
        super(context, resource, items);
        this.resourceId = resource;
        Log.d(TAG, "constructor called");
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        Log.d(TAG, "getView() called for pos=" + position);
        View view = convertView;
        if (view == null) {
            LayoutInflater inflater = LayoutInflater.from(getContext());
            view = inflater.inflate(resourceId, parent, false);
        }
        CurrencyRate item = getItem(position);
        if (item != null) {
            TextView txtCode = view.findViewById(R.id.txtCode);
            TextView txtRate = view.findViewById(R.id.txtRate);
            txtCode.setText(item.getCode());
            txtRate.setText(String.valueOf(item.getRate()));
        }
        return view;
    }
}
