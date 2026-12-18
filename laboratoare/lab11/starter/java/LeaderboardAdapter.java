package ro.so.android.numeprenume;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

// Laboratorul 11: leaga clasamentul de randurile din RecyclerView.
// Este acelasi tipar ca GameResultAdapter de la Laboratorul 7 si foloseste
// acelasi layout de rand, item_game_result.xml.
public class LeaderboardAdapter extends RecyclerView.Adapter<LeaderboardAdapter.ViewHolder> {
    private final Context context;
    private final List<OnlineScore> items = new ArrayList<>();
    private String myUid;

    public LeaderboardAdapter(Context context) {
        this.context = context;
    }

    // myUid ne ajuta sa marcam randul jucatorului curent.
    public void setItems(List<OnlineScore> scores, String myUid) {
        this.myUid = myUid;
        items.clear();
        items.addAll(scores);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_game_result, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        OnlineScore item = items.get(position);

        // De exemplu: "1. Scor: 11".
        holder.title.setText(context.getString(
                R.string.leaderboard_row, position + 1, item.score));

        if (item.uid.equals(myUid)) {
            holder.player.setText(R.string.leaderboard_you);
        } else {
            // Nu avem nume; aratam primele 6 caractere din UID.
            String shortUid = item.uid.substring(0, Math.min(6, item.uid.length()));
            holder.player.setText(context.getString(R.string.leaderboard_player, shortUid));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView player;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.textResultTitle);
            player = itemView.findViewById(R.id.textResultDate);
        }
    }
}
