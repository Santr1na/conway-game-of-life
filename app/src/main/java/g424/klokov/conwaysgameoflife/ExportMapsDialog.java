package g424.klokov.conwaysgameoflife;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.widget.Button;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ExportMapsDialog extends Dialog {
    private ExportMapItemAdapter adapter;
    private ConwayApiClient api;
    private OnExportListener listener;

    public ExportMapsDialog(@NonNull Context context) {
        super(context, android.R.style.Theme_Dialog);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_export_maps);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        api = new ConwayApiClient(ConwayApiClient.BASE_URL);
        RecyclerView list = findViewById(R.id.export_list);
        list.setLayoutManager(new LinearLayoutManager(context));
        adapter = new ExportMapItemAdapter();
        list.setAdapter(adapter);

        Button btnOk = findViewById(R.id.btn_export_ok);
        Button btnCancel = findViewById(R.id.btn_export_cancel);

        btnOk.setOnClickListener(v -> {
            List<GameMap> selected = adapter.getSelectedMaps();
            if (selected.isEmpty()) {
                Toast.makeText(getContext(), "Выберите хотя бы одну карту", Toast.LENGTH_SHORT).show();
                return;
            }
            if (listener != null) listener.onExport(selected);
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());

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
                Toast.makeText(getContext(), message, Toast.LENGTH_LONG).show();
                dismiss();
            }
        });
    }

    public void setOnExportListener(OnExportListener listener) {
        this.listener = listener;
    }

    public interface OnExportListener {
        void onExport(List<GameMap> selectedMaps);
    }
}
