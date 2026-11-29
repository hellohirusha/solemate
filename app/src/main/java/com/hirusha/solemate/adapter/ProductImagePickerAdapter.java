package com.hirusha.solemate.adapter;

import android.content.Context;
import android.net.Uri;
import android.view.*;
import android.widget.*;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.hirusha.solemate.R;

import java.util.List;

public class ProductImagePickerAdapter extends RecyclerView.Adapter<ProductImagePickerAdapter.ViewHolder> {

    private final Context context;
    private final List<Uri> uris;

    public ProductImagePickerAdapter(Context context, List<Uri> uris) {
        this.context = context;
        this.uris = uris;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_image_picker, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder h, int position) {
        Glide.with(context).load(uris.get(position)).centerCrop().into(h.ivImage);
        h.btnRemove.setOnClickListener(v -> {
            int pos = h.getAdapterPosition();
            if (pos >= 0 && pos < uris.size()) {
                uris.remove(pos);
                notifyItemRemoved(pos);
            }
        });
    }

    @Override
    public int getItemCount() {
        return uris.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivImage;
        ImageButton btnRemove;

        ViewHolder(View v) {
            super(v);
            ivImage = v.findViewById(R.id.ivImage);
            btnRemove = v.findViewById(R.id.btnRemove);
        }
    }
}
