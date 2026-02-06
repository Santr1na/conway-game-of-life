package g424.klokov.conwaysgameoflife;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.Locale;

public class GameActivity extends AppCompatActivity {
    public static final String EXTRA_MAP_ID = "map_id";

    private int mapId;
    private GameMap currentMap;
    private GameOfLifeView gameView;
    private TextView titleSimulation;
    private TextView labelSize;
    private ConwayApiClient api;
    private Handler timerHandler;
    private Runnable timerStep;
    private boolean running;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_game);

        mapId = getIntent().getIntExtra(EXTRA_MAP_ID, 0);
        if (mapId <= 0) {
            Toast.makeText(this, "Ошибка: карта не выбрана", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        api = new ConwayApiClient(ConwayApiClient.BASE_URL);
        gameView = findViewById(R.id.game_view);
        titleSimulation = findViewById(R.id.title_simulation);
        labelSize = findViewById(R.id.label_size);

        timerHandler = new Handler(Looper.getMainLooper());
        timerStep = () -> {
            if (running) {
                gameView.step();
                long delayMs = getSimulationDelayMs();
                timerHandler.postDelayed(timerStep, delayMs);
            }
        };

        findViewById(R.id.btn_save).setOnClickListener(v -> saveMap());
        findViewById(R.id.btn_start).setOnClickListener(v -> startSimulation());
        findViewById(R.id.btn_step).setOnClickListener(v -> {
            stopSimulation();
            gameView.step();
        });
        findViewById(R.id.btn_stop).setOnClickListener(v -> stopSimulation());
        findViewById(R.id.btn_edit).setOnClickListener(v -> openEditDialog());
        findViewById(R.id.btn_delete).setOnClickListener(v -> openDeleteConfirm());

        gameView.setOnCellsChanged(this::updateLabelSize);

        labelSize.setOnClickListener(v -> openEditDialog());

        loadMap();
    }

    @Override
    protected void onPause() {
        super.onPause();
        stopSimulation();
    }

    private void loadMap() {
        api.getMap(mapId, new ConwayApiClient.Callback<GameMap>() {
            @Override
            public void onSuccess(GameMap map) {
                currentMap = map;
                applyMapToView();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(GameActivity.this, message, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    private void applyMapToView() {
        if (currentMap == null) return;
        titleSimulation.setText(getString(R.string.simulation_title, currentMap.getName()));
        gameView.setSize(currentMap.getWidth(), currentMap.getHeight());
        gameView.setCells(currentMap.getCells());
        gameView.setEditMode(false);
        updateLabelSize();
    }

    private void updateLabelSize() {
        if (currentMap != null) {
            labelSize.setText(String.format(Locale.getDefault(), "Ширина: %d × Высота: %d", currentMap.getWidth(), currentMap.getHeight()));
        }
    }

    private long getSimulationDelayMs() {
        int speed = SettingsActivity.getSpeed(this);
        return 600 - (speed * 5);
    }

    private void startSimulation() {
        if (running) return;
        gameView.setEditMode(false);
        running = true;
        timerHandler.post(timerStep);
    }

    private void stopSimulation() {
        running = false;
        timerHandler.removeCallbacks(timerStep);
    }

    private void saveMap() {
        if (currentMap == null) return;
        stopSimulation();
        String cells = gameView.getCellsString();
        api.updateMap(currentMap.getId(), null, null, null, cells, new ConwayApiClient.Callback<GameMap>() {
            @Override
            public void onSuccess(GameMap map) {
                currentMap = map;
                Toast.makeText(GameActivity.this, "Сохранено", Toast.LENGTH_SHORT).show();
            }

            @Override
            public void onError(String message) {
                Toast.makeText(GameActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openEditDialog() {
        stopSimulation();
        if (currentMap == null) return;
        MapEditDialog d = new MapEditDialog(this, currentMap.getName(), currentMap.getWidth(), currentMap.getHeight(), true);
        d.setListener((name, width, height) -> {
            api.updateMap(currentMap.getId(), name, width, height, gameView.getCellsString(), new ConwayApiClient.Callback<GameMap>() {
                @Override
                public void onSuccess(GameMap map) {
                    currentMap = map;
                    applyMapToView();
                    Toast.makeText(GameActivity.this, "Карта обновлена", Toast.LENGTH_SHORT).show();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(GameActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });
        d.show();
    }

    private void openDeleteConfirm() {
        stopSimulation();
        ConfirmDialog d = new ConfirmDialog(this, getString(R.string.delete_confirm), getString(R.string.delete));
        d.setOnConfirm(() -> {
            api.deleteMap(mapId, new ConwayApiClient.Callback<Void>() {
                @Override
                public void onSuccess(Void result) {
                    Toast.makeText(GameActivity.this, "Карта удалена", Toast.LENGTH_SHORT).show();
                    finish();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(GameActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });
        d.show();
    }

}
