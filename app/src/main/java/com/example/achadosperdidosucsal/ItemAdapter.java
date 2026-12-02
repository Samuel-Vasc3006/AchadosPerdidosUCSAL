package com.example.achadosperdidosucsal;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.TextView;
import androidx.annotation.NonNull;
import java.util.List;

public class ItemAdapter extends ArrayAdapter<ItemAchado> {
    public ItemAdapter(Context context, List<ItemAchado> itens) { super(context, 0, itens); }

    @NonNull
    @Override
    public View getView(int position, View convertView, @NonNull ViewGroup parent) {
        if (convertView == null) convertView = LayoutInflater.from(getContext()).inflate(R.layout.item_achado, parent, false);
        ItemAchado item = getItem(position);
        TextView nome = convertView.findViewById(R.id.txtNomeItem);
        TextView status = convertView.findViewById(R.id.txtStatusItem);
        TextView detalhes = convertView.findViewById(R.id.txtDetalhesItem);
        if (item != null) {
            nome.setText(item.getNome());
            status.setText(item.getStatus());
            String midia = item.getTipoMidia() == null || item.getTipoMidia().isEmpty() ? "Sem mídia" : item.getTipoMidia();
            detalhes.setText(item.getLocal() + " • " + item.getData() + "
" + midia);
        }
        return convertView;
    }
}
