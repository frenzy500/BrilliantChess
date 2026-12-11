package com.example.brilliantchess;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import java.util.ArrayList;

public class ChessGameAdapter extends ArrayAdapter<ChessGame> {

    public ChessGameAdapter(Context context, ArrayList<ChessGame> games) {
        super(context, 0, games);
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext()).inflate(R.layout.row_game, parent, false);
        }

        ChessGame game = getItem(position);

        TextView tvRowOpponent = convertView.findViewById(R.id.tvRowOpponent);
        TextView tvRowInfo = convertView.findViewById(R.id.tvRowInfo);
        TextView tvRowResult = convertView.findViewById(R.id.tvRowResult);

        tvRowOpponent.setText(game.getOpponentText());
        tvRowInfo.setText(game.getInfoText());
        tvRowResult.setText(game.getResultText());

        return convertView;
    }
}