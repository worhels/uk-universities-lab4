package com.example.ukuniversities.ui.list;

import android.view.LayoutInflater;
import android.view.MotionEvent;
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
    private String sourceStatus = "REMOTE";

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

    public void setSourceStatus(String status) {
        String next = status == null ? "CACHE" : status;
        if (next.equals(sourceStatus)) return;
        sourceStatus = next;
        notifyItemRangeChanged(0, getItemCount());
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
        holder.meta.setText(university.country.toUpperCase(java.util.Locale.ROOT)
                + "  /  " + university.alphaTwoCode);
        holder.domain.setText(domain);
        boolean cached = "CACHE".equals(sourceStatus) || "OFFLINE".equals(sourceStatus);
        holder.source.setText("●  " + ("SYNCING".equals(sourceStatus) ? "SYNCING" : cached ? "CACHED" : "REMOTE"));
        holder.source.setTextColor(holder.itemView.getContext().getColor(cached
                ? R.color.success : R.color.accent));
        holder.source.setBackgroundResource(cached ? R.drawable.bg_status_cache : R.drawable.bg_status_remote);
        String initials = university.name.trim().isEmpty() ? "U" : university.name.trim().substring(0, 1).toUpperCase();
        holder.initials.setText(initials);
        holder.itemView.setOnTouchListener((view, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                view.animate().scaleX(0.985f).scaleY(0.985f).setDuration(85L).start();
            } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(110L).start();
            }
            return false;
        });
        holder.itemView.setOnClickListener(view -> listener.onUniversityClick(university));
    }

    static final class UniversityViewHolder extends RecyclerView.ViewHolder {
        final TextView name;
        final TextView meta;
        final TextView domain;
        final TextView source;
        final TextView initials;

        UniversityViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.universityName);
            meta = itemView.findViewById(R.id.universityMeta);
            domain = itemView.findViewById(R.id.universityDomain);
            source = itemView.findViewById(R.id.cardSource);
            initials = itemView.findViewById(R.id.initials);
        }
    }
}
