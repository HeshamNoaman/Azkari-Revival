package com.dot.azkari;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.BaseAdapter;
import android.widget.ListAdapter;
import android.widget.ListView;
import android.widget.TextView;
import com.dot.constants.ApplicationConstants;

/* JADX INFO: loaded from: classes.dex */
public class HelpActivity extends Activity {
    private HelpMenuItemAdapter helpAdapter;

    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.help);
        initializeHelpHeader();
        this.helpAdapter = new HelpMenuItemAdapter(getResources().getStringArray(R.array.help_menu));
        ListView helpLis = (ListView) findViewById(R.id.lsv_helpMenu);
        helpLis.setAdapter((ListAdapter) this.helpAdapter);
        helpLis.setOnItemClickListener(new AdapterView.OnItemClickListener() { // from class: com.dot.azkari.HelpActivity.1
            @Override // android.widget.AdapterView.OnItemClickListener
            public void onItemClick(AdapterView<?> parent, View selectedItem, int postition, long arg3) {
                TextView txt = (TextView) selectedItem.findViewById(R.id.txv_helpMenuItem);
                if (txt != null && txt.getTag() != null) {
                    String topic = txt.getTag().toString();
                    HelpViewActivity.setHelpTopic(topic);
                    Intent intent = new Intent(HelpActivity.this, (Class<?>) HelpViewActivity.class);
                    intent.putExtra(HelpViewActivity.EXTRA_HELP_TOPIC, topic);
                    HelpActivity.this.startActivity(intent);
                }
            }
        });
    }

    private void initializeHelpHeader() {
        TextView txv = (TextView) findViewById(R.id.txv_helpHeader);
        boolean isRtl = DialogHelper.isRtlLanguage();
        txv.setGravity(isRtl
                ? (Gravity.RIGHT | Gravity.CENTER_VERTICAL)
                : (Gravity.LEFT | Gravity.CENTER_VERTICAL));
        Utils.setText(txv, getResources().getString(R.string.help_menu));
    }

    private class HelpMenuItemAdapter extends BaseAdapter {
        private final String[] dataSet;
        private final LayoutInflater inflater;

        public HelpMenuItemAdapter(String[] data) {
            this.dataSet = data;
            this.inflater = LayoutInflater.from(HelpActivity.this);
        }

        @Override // android.widget.Adapter
        public int getCount() {
            return this.dataSet != null ? this.dataSet.length : 0;
        }

        @Override // android.widget.Adapter
        public Object getItem(int position) {
            return this.dataSet[position];
        }

        @Override // android.widget.Adapter
        public long getItemId(int position) {
            return position;
        }

        @Override // android.widget.Adapter
        public View getView(int position, View convertView, ViewGroup parent) {
            if (convertView == null) {
                convertView = this.inflater.inflate(R.layout.help_menu_item, parent, false);
            }
            boolean isRtl = ApplicationConstants.APPLICATION_LANGUAGE_DIRECTION != ApplicationConstants.Direction.LTR;
            convertView.setLayoutDirection(isRtl ? View.LAYOUT_DIRECTION_RTL : View.LAYOUT_DIRECTION_LTR);
            TextView txv = (TextView) convertView.findViewById(R.id.txv_helpMenuItem);
            txv.setTag(this.dataSet[position]);
            if (isRtl) {
                txv.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
            } else {
                txv.setGravity(Gravity.LEFT | Gravity.CENTER_VERTICAL);
            }
            Utils.setText(txv, this.dataSet[position]);
            return convertView;
        }
    }

    @Override // android.app.Activity
    protected void onResume() {
        Utils.setLocale(getBaseContext());
        super.onResume();
    }
}
