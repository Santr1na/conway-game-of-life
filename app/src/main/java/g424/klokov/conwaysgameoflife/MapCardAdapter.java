package g424.klokov.conwaysgameoflife;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class MapCardAdapter extends RecyclerView.Adapter<MapCardAdapter.ViewHolder> {
    private final List<GameMap> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd.MM.yyyy", Locale.getDefault());
    private OnMapClickListener clickListener;

    public void setItems(List<GameMap> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public void setOnMapClickListener(OnMapClickListener listener) {
        this.clickListener = listener;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_map_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameMap map = items.get(position);
        holder.cardNumber.setText("#" + (position + 1));
        holder.cardName.setText(map.getName());
        holder.cardWidth.setText("Ширина: " + map.getWidth());
        holder.cardHeight.setText("Высота: " + map.getHeight());
        holder.cardDate.setText(dateFormat.format(new Date(map.getCreated_at() * 1000L)));
        holder.itemView.setOnClickListener(v -> {
            if (clickListener != null) clickListener.onMapClick(map);
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        TextView cardNumber, cardName, cardWidth, cardHeight, cardDate;

        ViewHolder(View itemView) {
            super(itemView);
            cardNumber = itemView.findViewById(R.id.card_number);
            cardName = itemView.findViewById(R.id.card_name);
            cardWidth = itemView.findViewById(R.id.card_width);
            cardHeight = itemView.findViewById(R.id.card_height);
            cardDate = itemView.findViewById(R.id.card_date);
        }
    }

    public interface OnMapClickListener {
        void onMapClick(GameMap map);
    }
}
