package com.example.sakaydabaw;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;

public class DriverAdapter extends RecyclerView.Adapter<DriverAdapter.ViewHolder> {

    private List<Driver> drivers;

    public DriverAdapter(List<Driver> drivers) {
        this.drivers = drivers;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, vehicle, rating, distance;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.tvDriverName);
            vehicle = itemView.findViewById(R.id.tvDriverVehicle);
            rating = itemView.findViewById(R.id.tvDriverRating);
            distance = itemView.findViewById(R.id.tvDriverDistance);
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
    }

    @Override
    public int getItemCount() {
        return drivers.size();
    }
}