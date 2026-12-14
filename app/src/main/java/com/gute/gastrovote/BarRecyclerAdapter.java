package com.gute.gastrovote;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BarRecyclerAdapter extends RecyclerView.Adapter<BarRecyclerAdapter.ViewHolder> {


    // comentarios de clase vieres 11/12/26
    // Declaramos interfaz para el evento de click
    public interface ListItemClick{
        void onListItemClick(int position);
    }

    private final List<Bar> bars;
    private final ListItemClick listener;

    public BarRecyclerAdapter(List<Bar> bars, ListItemClick listener) {
        this.bars = bars;
        this.listener = listener;
    }


    public class ViewHolder extends RecyclerView.ViewHolder implements View.OnClickListener {

        private final TextView tvTitle, tvSubtitle;
        private final ImageView ivFavorite, ivDone;

        // Constructor
        public ViewHolder(@NonNull View v){
            super(v);
            tvTitle = v.findViewById(R.id.tvTitle);
            tvSubtitle = v.findViewById(R.id.tvSubtitle);
            ivFavorite = v.findViewById(R.id.ivFavorite);
            ivDone = v.findViewById(R.id.ivDone);
            v.setOnClickListener(this);
        }

        public TextView getTvTitle() {
            return tvTitle;
        }

        public TextView getTvSubtitle() {
            return tvSubtitle;
        }

        public ImageView getIvFavorite() {
            return ivFavorite;
        }

        public ImageView getIvDone() {
            return ivDone;
        }

        // list item onClick listener
        @Override
        public void onClick(View v) {
            int position = getBindingAdapterPosition();
            if (position != RecyclerView.NO_POSITION){
                listener.onListItemClick(position);
            }
        }


    }


    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.bar_list_card, parent, false);
        return new ViewHolder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Bar bar = bars.get(position);
        holder.getTvTitle().setText(bar.getBarName());
        holder.getTvSubtitle().setText(bar.getTapaName());
        holder.getIvFavorite().setImageResource(bar.isFav() ? R.drawable.ic_heart : R.drawable.ic_heart_grayscale);
        holder.getIvDone().setVisibility(bar.isDone() ? View.VISIBLE : View.INVISIBLE);
    }

    @Override
    public int getItemCount() {
        return bars.size();
    }
}
