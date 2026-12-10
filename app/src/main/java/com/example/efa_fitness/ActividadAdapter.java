package com.example.efa_fitness;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.List;

public class ActividadAdapter extends ArrayAdapter<Actividad> {

    public ActividadAdapter(@NonNull Context context, @NonNull List<Actividad> actividades) {
        super(context, 0, actividades);
    }

    @NonNull
    @Override
    public View getView(int position, @Nullable View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) {
            convertView = LayoutInflater.from(getContext())
                    .inflate(R.layout.item_actividad, parent, false);
        }

        Actividad actividad = getItem(position);

        TextView tvNombre = convertView.findViewById(R.id.tvNombre);
        TextView tvDescripcion = convertView.findViewById(R.id.tvDescripcion);
        TextView tvCategoria = convertView.findViewById(R.id.tvCategoria);

        if (actividad != null) {
            tvNombre.setText(actividad.getNombre());
            tvDescripcion.setText(actividad.getDescripcion());
            tvCategoria.setText(getContext().getString(
                    R.string.label_category,
                    actividad.getCategoria()
            ));
        }

        return convertView;
    }
}
