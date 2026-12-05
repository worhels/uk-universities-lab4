package com.example.ukuniversities.ui.list;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.example.ukuniversities.R;
import com.example.ukuniversities.model.local.UniversityEntity;

public final class UniversityAdapter extends ListAdapter<UniversityEntity, UniversityAdapter.UniversityViewHolder> {
    public interface OnUniversityClickListener {
        void onUniversityClick(UniversityEntity university);
    }

    private final OnUniversityClickListener listener;

    public UniversityAdapter(OnUniversityClickListener listener) {
        super(new DiffUtil.ItemCallback<UniversityEntity>() {
            @Override
            public boolean areItemsTheSame(@NonNull UniversityEntity oldItem, @NonNull UniversityEntity newItem) {
                return oldItem.id.equals(newItem.id);
            }

            @Override
            public boolean areContentsTheSame(@NonNull UniversityEntity oldItem, @NonNull UniversityEntity newItem) {
                return oldItem.name.equals(newItem.name) && oldItem.country.equals(newItem.country)
                        && oldItem.domainsJson.equals(newItem.domainsJson)
                        && oldItem.webPagesJson.equals(newItem.webPagesJson);
            }
        });
        this.listener = listener;
    }

    @NonNull
    @Override
    public UniversityViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View item = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_university, parent, false);
        return new UniversityViewHolder(item);
    }

    @Override
    public void onBindViewHolder(@NonNull UniversityViewHolder holder, int position) {
        UniversityEntity university = getItem(position);
        holder.name.setText(university.name);
        String domain = com.example.ukuniversities.mapper.UniversityMapper.readList(university.domainsJson)
                .stream().findFirst().orElse("Website unavailable");
        holder.meta.setText(university.country + "  ·  " + university.alphaTwoCode + "  ·  " + domain);
        String initials = university.name.trim().isEmpty() ? "U" : university.name.trim().substring(0, 1).toUpperCase();
        holder.initials.setText(initials);
        holder.itemView.setOnClickListener(view -> listener.onUniversityClick(university));
    }

    static final class UniversityViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView meta;
        final TextView initials;

        UniversityViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.universityName);
            meta = itemView.findViewById(R.id.universityMeta);
            initials = itemView.findViewById(R.id.initials);
        }
    }
}
