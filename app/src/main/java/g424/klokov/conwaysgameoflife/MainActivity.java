package g424.klokov.conwaysgameoflife;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.floatingactionbutton.FloatingActionButton;

import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView recyclerMaps;
    private MapCardAdapter adapter;
    private ConwayApiClient api;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_maps);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        api = new ConwayApiClient(ConwayApiClient.BASE_URL);
        recyclerMaps = findViewById(R.id.recycler_maps);
        recyclerMaps.setLayoutManager(new LinearLayoutManager(this));
        adapter = new MapCardAdapter();
        recyclerMaps.setAdapter(adapter);

        adapter.setOnMapClickListener(map -> {
            Intent i = new Intent(MainActivity.this, GameActivity.class);
            i.putExtra(GameActivity.EXTRA_MAP_ID, map.getId());
            startActivity(i);
        });

        findViewById(R.id.btn_settings).setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, SettingsActivity.class));
        });

        FloatingActionButton fabAdd = findViewById(R.id.fab_add);
        fabAdd.setOnClickListener(v -> openCreateDialog());
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadMaps();
    }

    private void loadMaps() {
        api.getMaps(new ConwayApiClient.Callback<List<GameMap>>() {
            @Override
            public void onSuccess(List<GameMap> result) {
                adapter.setItems(result);
            }

            @Override
            public void onError(String message) {
                Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void openCreateDialog() {
        MapEditDialog d = new MapEditDialog(this, "Новая карта", 10, 10, false);
        d.setListener((name, width, height) -> {
            api.createMap(name, width, height, null, new ConwayApiClient.Callback<GameMap>() {
                @Override
                public void onSuccess(GameMap map) {
                    Toast.makeText(MainActivity.this, "Карта создана", Toast.LENGTH_SHORT).show();
                    loadMaps();
                }

                @Override
                public void onError(String message) {
                    Toast.makeText(MainActivity.this, message, Toast.LENGTH_LONG).show();
                }
            });
        });
        d.show();
    }
}
