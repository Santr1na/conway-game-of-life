package g424.klokov.conwaysgameoflife;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class ExportMapItemAdapter extends RecyclerView.Adapter<ExportMapItemAdapter.ViewHolder> {
    private final List<GameMap> items = new ArrayList<>();
    private final Set<Integer> selectedIds = new HashSet<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());

    public void setItems(List<GameMap> list) {
        items.clear();
        selectedIds.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public List<GameMap> getSelectedMaps() {
        List<GameMap> result = new ArrayList<>();
        for (GameMap m : items) {
            if (selectedIds.contains(m.getId())) result.add(m);
        }
        return result;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_export_map, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameMap map = items.get(position);
        holder.number.setText(String.valueOf(position + 1));
        holder.name.setText(map.getName());
        holder.width.setText(String.valueOf(map.getWidth()));
        holder.height.setText(String.valueOf(map.getHeight()));
        holder.date.setText(dateFormat.format(new Date(map.getCreated_at() * 1000L)));
        holder.checkbox.setChecked(selectedIds.contains(map.getId()));
        holder.checkbox.setOnCheckedChangeListener(null);
        holder.checkbox.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) selectedIds.add(map.getId());
            else selectedIds.remove(map.getId());
        });
        holder.itemView.setOnClickListener(v -> {
            holder.checkbox.setChecked(!holder.checkbox.isChecked());
            if (holder.checkbox.isChecked()) selectedIds.add(map.getId());
            else selectedIds.remove(map.getId());
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView number, name, width, height, date;
        CheckBox checkbox;

        ViewHolder(View itemView) {
            super(itemView);
            number = itemView.findViewById(R.id.export_number);
            name = itemView.findViewById(R.id.export_name);
            width = itemView.findViewById(R.id.export_width);
            height = itemView.findViewById(R.id.export_height);
            date = itemView.findViewById(R.id.export_date);
            checkbox = itemView.findViewById(R.id.export_checkbox);
        }
    }
}
