package g424.klokov.conwaysgameoflife;

import android.app.Dialog;
import android.content.Context;
import android.os.Bundle;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;

public class MapEditDialog extends Dialog {
    private final String initialName;
    private final int initialWidth;
    private final int initialHeight;
    private final boolean isEdit;
    private Listener listener;

    public MapEditDialog(@NonNull Context context, String name, int width, int height, boolean isEdit) {
        super(context, android.R.style.Theme_Dialog);
        this.initialName = name != null ? name : "";
        this.initialWidth = width > 0 ? width : 10;
        this.initialHeight = height > 0 ? height : 10;
        this.isEdit = isEdit;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_map_edit);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }

        EditText editName = findViewById(R.id.edit_name);
        EditText editWidth = findViewById(R.id.edit_width);
        EditText editHeight = findViewById(R.id.edit_height);
        Button btnOk = findViewById(R.id.btn_ok);
        Button btnCancel = findViewById(R.id.btn_cancel);

        editName.setText(initialName);
        editWidth.setText(String.valueOf(initialWidth));
        editHeight.setText(String.valueOf(initialHeight));

        btnOk.setOnClickListener(v -> {
            String name = editName.getText() != null ? editName.getText().toString().trim() : "";
            if (name.isEmpty() && isEdit) {
                Toast.makeText(getContext(), R.string.enter_name, Toast.LENGTH_SHORT).show();
                return;
            }
            if (name.isEmpty()) name = "Новая карта";
            int w = parsePositive(editWidth.getText() != null ? editWidth.getText().toString() : "", 10);
            int h = parsePositive(editHeight.getText() != null ? editHeight.getText().toString() : "", 10);
            if (w < 1 || w > 500 || h < 1 || h > 500) {
                Toast.makeText(getContext(), "Ширина и высота от 1 до 500", Toast.LENGTH_SHORT).show();
                return;
            }
            if (listener != null) {
                listener.onConfirm(name, w, h);
            }
            dismiss();
        });

        btnCancel.setOnClickListener(v -> dismiss());
    }

    private static int parsePositive(String s, int def) {
        if (s == null) return def;
        s = s.trim();
        if (s.isEmpty()) return def;
        try {
            int n = Integer.parseInt(s);
            return n > 0 ? n : def;
        } catch (NumberFormatException e) {
            return def;
        }
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    public interface Listener {
        void onConfirm(String name, int width, int height);
    }
}
