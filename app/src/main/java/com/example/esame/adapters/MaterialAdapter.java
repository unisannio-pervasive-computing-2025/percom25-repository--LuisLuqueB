package com.example.esame.adapters;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.esame.R;
import com.example.esame.models.MaterialItem;

import java.util.List;

public class MaterialAdapter extends RecyclerView.Adapter<MaterialAdapter.MyViewHolder> {

    Context context;
    List<MaterialItem> list;

    public MaterialAdapter(Context context, List<MaterialItem> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public MyViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(context)
                .inflate(R.layout.item_material, parent, false);
        return new MyViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull MyViewHolder holder, int position) {
        MaterialItem item = list.get(position);

        holder.title.setText(item.getTitle());
        holder.description.setText(item.getDescription());
        holder.type.setText(item.getType() != null ? item.getType().toUpperCase() : "");
        holder.url.setText("🔗 Apri link");
        holder.date.setText(item.getDate() != null ? "📅 " + item.getDate() : "");

        holder.url.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(item.getUrl()));
            v.getContext().startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    public static class MyViewHolder extends RecyclerView.ViewHolder {

        TextView title, description, type, url, date;

        public MyViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvTitle);
            description = itemView.findViewById(R.id.tvDescription);
            type = itemView.findViewById(R.id.tvType);
            url = itemView.findViewById(R.id.tvUrl);
            date = itemView.findViewById(R.id.tvDate);
        }
    }
}