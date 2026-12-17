package com.example.sakaydabaw;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DriverAdapter extends RecyclerView.Adapter<DriverAdapter.ViewHolder> {

    private List<Driver> drivers;
    private OnRideClickListener onRideClickListener;

    public interface OnRideClickListener {
        void onRideClick(Driver driver);
    }

    public DriverAdapter(List<Driver> drivers, OnRideClickListener listener) {
        this.drivers = drivers;
        this.onRideClickListener = listener;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, vehicle, rating, distance;
        MaterialButton btnChoose;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvDriverName);
            vehicle = itemView.findViewById(R.id.tvDriverVehicle);
            rating = itemView.findViewById(R.id.tvDriverRating);
            distance = itemView.findViewById(R.id.tvDriverDistance);
            btnChoose = itemView.findViewById(R.id.btnChoose);
        }
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_driver, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        Driver driver = drivers.get(position);
        holder.name.setText(driver.getName());
        holder.vehicle.setText(driver.getVehicle());
        holder.rating.setText("★ " + driver.getRating());
        holder.distance.setText(driver.getDistance());

        if (holder.btnChoose != null) {
            holder.btnChoose.setOnClickListener(v -> {
                if (onRideClickListener != null) {
                    onRideClickListener.onRideClick(driver);
                }
            });
        }
    }

    @Override
    public int getItemCount() {
        return drivers.size();
    }
}
