package com.example.yonho_soybean_menu;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class MenuAdapter extends RecyclerView.Adapter<RecyclerView.ViewHolder> {

    public interface OnQuantityChangeListener {
        void onQuantityChanged(List<MenuSpecRow> rows, MenuSpecRow changedRow);
    }

    private final List<MenuSpecRow> rows;
    private final OnQuantityChangeListener listener;

    public MenuAdapter(List<MenuSpecRow> rows, OnQuantityChangeListener listener) {
        this.rows = rows;
        this.listener = listener;
    }

    @Override
    public int getItemViewType(int position) {
        return rows.get(position).getType();
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    @NonNull
    @Override
    public RecyclerView.ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        if (viewType == MenuSpecRow.TYPE_HEADER) {
            View view = inflater.inflate(R.layout.item_menu_header, parent, false);
            return new HeaderViewHolder(view);
        }
        View view = inflater.inflate(R.layout.item_menu_dish, parent, false);
        return new DishViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull RecyclerView.ViewHolder holder, int position) {
        MenuSpecRow row = rows.get(position);

        if (holder instanceof HeaderViewHolder) {
            HeaderViewHolder headerHolder = (HeaderViewHolder) holder;
            headerHolder.tvCategory.setText(row.getCategory());
            return;
        }

        DishViewHolder dishHolder = (DishViewHolder) holder;
        if (row.getImageResId() != 0) {
            dishHolder.ivDish.setImageResource(row.getImageResId());
        } else {
            dishHolder.ivDish.setImageResource(R.drawable.hotsoy);
        }

        dishHolder.tvNamePrice.setText(row.getName() + " " + row.getPrice() + "元");
        dishHolder.tvQty.setText(String.valueOf(row.getQuantity()));

        dishHolder.btnPlus.setOnClickListener(v -> {
            int pos = dishHolder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            MenuSpecRow target = rows.get(pos);
            target.setQuantity(target.getQuantity() + 1);
            notifyItemChanged(pos);
            if (listener != null) {
                listener.onQuantityChanged(rows, target);
            }
        });

        dishHolder.btnMinus.setOnClickListener(v -> {
            int pos = dishHolder.getBindingAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;
            MenuSpecRow target = rows.get(pos);
            target.setQuantity(target.getQuantity() - 1);
            notifyItemChanged(pos);
            if (listener != null) {
                listener.onQuantityChanged(rows, target);
            }
        });
    }

    static class HeaderViewHolder extends RecyclerView.ViewHolder {
        final TextView tvCategory;

        HeaderViewHolder(@NonNull View itemView) {
            super(itemView);
            tvCategory = itemView.findViewById(R.id.tvCategory);
        }
    }

    static class DishViewHolder extends RecyclerView.ViewHolder {
        final ImageView ivDish;
        final TextView tvNamePrice;
        final Button btnMinus;
        final TextView tvQty;
        final Button btnPlus;

        DishViewHolder(@NonNull View itemView) {
            super(itemView);
            ivDish = itemView.findViewById(R.id.img_view_dish);
            tvNamePrice = itemView.findViewById(R.id.tv_name_price);
            btnMinus = itemView.findViewById(R.id.btn_r1_amount);
            tvQty = itemView.findViewById(R.id.tv_amount_item);
            btnPlus = itemView.findViewById(R.id.btn_p1_amount);
        }
    }
}