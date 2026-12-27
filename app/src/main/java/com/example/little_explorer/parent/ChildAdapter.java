package com.example.little_explorer.parent;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.little_explorer.R;

import java.util.ArrayList;

public class ChildAdapter extends ArrayAdapter<ChildProfile> {

    private final int[] cardBackgrounds = {
            R.drawable.explorer_child_card_blue,
            R.drawable.explorer_child_card_green,
            R.drawable.explorer_child_card_purple
    };

    public ChildAdapter(Context context,
                        ArrayList<ChildProfile> childList) {

        super(context, 0, childList);
    }

    @NonNull
    @Override
    public View getView(int position,
                        @Nullable View convertView,
                        @NonNull ViewGroup parent) {

        if (convertView == null) {

            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.list_child_layout,
                            parent, false);
        }

        ChildProfile child = getItem(position);

        TextView textAvatar =
                convertView.findViewById(R.id.textAvatar);

        TextView textChildName =
                convertView.findViewById(R.id.textChildName);

        TextView textChildAge =
                convertView.findViewById(R.id.textChildAge);

        TextView textChildStars =
                convertView.findViewById(R.id.textChildStars);

        View childCard =
                convertView.findViewById(R.id.childCard);

        childCard.setBackgroundResource(
                cardBackgrounds[position % cardBackgrounds.length]
        );

        if (child != null) {

            textAvatar.setText(child.getAvatar());

            textChildName.setText(child.getName());

            textChildAge.setText(
                    child.getAge() + " years old"
            );

            textChildStars.setText(
                    "⭐ " + child.getTotalStars() + " stars"
            );
        }

        return convertView;
    }
}
