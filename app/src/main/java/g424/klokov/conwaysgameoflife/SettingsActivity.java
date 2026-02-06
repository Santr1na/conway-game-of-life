package g424.klokov.conwaysgameoflife;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.SeekBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class SettingsActivity extends AppCompatActivity {
    private static final String PREFS_NAME = "ConwaySettings";
    private static final String KEY_SPEED = "simulation_speed";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        setSupportActionBar(findViewById(R.id.toolbar));
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.settings);
        }

        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);

        SeekBar seekSpeed = findViewById(R.id.seek_speed);
        seekSpeed.setProgress(prefs.getInt(KEY_SPEED, 50));
        seekSpeed.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                prefs.edit().putInt(KEY_SPEED, progress).apply();
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {}

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {}
        });

        findViewById(R.id.btn_import_map).setOnClickListener(v ->
                Toast.makeText(this, R.string.import_map, Toast.LENGTH_SHORT).show());

        findViewById(R.id.btn_export_map).setOnClickListener(v -> {
            ExportMapsDialog dialog = new ExportMapsDialog(this);
            dialog.setOnExportListener(selected -> {
                if (selected.isEmpty()) return;
                Toast.makeText(this, "Выбрано карт: " + selected.size(), Toast.LENGTH_SHORT).show();
            });
            dialog.show();
        });

        findViewById(R.id.btn_save).setOnClickListener(v -> {
            prefs.edit().putInt(KEY_SPEED, seekSpeed.getProgress()).apply();
            Toast.makeText(this, getString(R.string.settings_saved), Toast.LENGTH_SHORT).show();
            finish();
        });
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    public static int getSpeed(android.content.Context context) {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).getInt(KEY_SPEED, 50);
    }
}
