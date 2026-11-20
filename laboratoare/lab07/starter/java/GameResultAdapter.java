package ro.so.android.numeprenume;

import android.content.Context;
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

// Leaga lista de partide de randurile din RecyclerView.
// Primeste date deja citite din baza; nu acceseaza baza.
public class GameResultAdapter extends RecyclerView.Adapter<GameResultAdapter.ViewHolder> {
    private final Context context;
    private final List<GameResult> items = new ArrayList<>();
    private final SimpleDateFormat dateFormat =
            new SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault());

    public GameResultAdapter(Context context) {
        this.context = context;
    }

    // Inlocuim lista si redesenam randurile.
    public void setItems(List<GameResult> results) {
        items.clear();
        items.addAll(results);
        notifyDataSetChanged();
    }

    // Creeaza View-ul si holder-ul unui rand.
    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game_result, parent, false);
        return new ViewHolder(view);
    }

    // Afiseaza datele pentru pozitia curenta. Setam toate campurile,
    // ca un rand reciclat sa nu pastreze textul altei partide.
    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        GameResult item = items.get(position);
        holder.title.setText(formatResult(item));
        holder.date.setText(dateFormat.format(new Date(item.finishedAt)));
    }

    // Numarul de randuri din lista.
    @Override
    public int getItemCount() {
        return items.size();
    }

    // De exemplu: "Scor: 5 · Ai pierdut".
    private String formatResult(GameResult item) {
        int outcomeText = GameState.Status.WON.name().equals(item.outcome)
                ? R.string.outcome_won
                : R.string.outcome_lost;

        return context.getString(
                R.string.history_result,
                item.resultValue,
                context.getString(outcomeText)
        );
    }

    // Pastreaza referintele catre View-urile unui rand.
    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView date;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textResultTitle);
            date = itemView.findViewById(R.id.textResultDate);
        }
    }
}
