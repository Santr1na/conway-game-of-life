package g424.klokov.conwaysgameoflife;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;

public class ConfirmDialog extends Dialog {
    private Runnable onConfirm;

    public ConfirmDialog(@NonNull Context context, String message, String confirmText) {
        super(context, android.R.style.Theme_Dialog);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        setContentView(R.layout.dialog_confirm);
        if (getWindow() != null) {
            getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        TextView msg = findViewById(R.id.dialog_message);
        if (msg != null) msg.setText(message);
        Button yes = findViewById(R.id.btn_yes);
        if (yes != null) yes.setText(confirmText);
        Button no = findViewById(R.id.btn_no);
        if (no != null) no.setOnClickListener(v -> dismiss());
        if (yes != null) yes.setOnClickListener(v -> {
            if (onConfirm != null) onConfirm.run();
            dismiss();
        });
    }

    public void setOnConfirm(Runnable onConfirm) {
        this.onConfirm = onConfirm;
    }
}
