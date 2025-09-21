package lk.cmb.myapplication;

import android.content.Context;
import android.net.Uri;
import android.util.Log; // Make sure Log is imported
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.google.android.gms.tasks.OnSuccessListener;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class adapter extends RecyclerView.Adapter<adapter.cardholder> {
    Context context;
    ArrayList<card> list;

    public adapter(Context context, ArrayList<card> list) {
        this.context = context;
        this.list = list;
    }

    @NonNull
    @Override
    public cardholder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Inflate the 'card.xml' layout for each item
        View v = LayoutInflater.from(context).inflate(R.layout.card, parent, false);
        return new cardholder(v);
    }

    @Override
    public void onBindViewHolder(@NonNull cardholder holder, int position) {
        card newsItem = list.get(position); // Get the current news item

        // Set Title and Content
        holder.title.setText(newsItem.getTitle());
        holder.content.setText(newsItem.getContent());

        // Format and set the timestamp to the date TextView
        if (newsItem.getTimestamp() > 0) {
            SimpleDateFormat sdf = new SimpleDateFormat("MMMM dd, yyyy", Locale.getDefault());
            String formattedDate = sdf.format(new Date(newsItem.getTimestamp()));
            holder.date.setText(formattedDate);
        } else {
            holder.date.setText(""); // Clear text if no valid timestamp
        }

        // Load image using Glide, handling Firebase Storage gs:// URLs
        String imageUrl = newsItem.getImageUrl();
        if (imageUrl != null && !imageUrl.isEmpty()) {
            if (imageUrl.startsWith("gs://")) {
                // If it's a gs:// URL, get the download URL from Firebase Storage
                try {
                    StorageReference storageRef = FirebaseStorage.getInstance().getReferenceFromUrl(imageUrl);
                    storageRef.getDownloadUrl().addOnSuccessListener(new OnSuccessListener<Uri>() {
                        @Override
                        public void onSuccess(Uri uri) {
                            Glide.with(context)
                                    .load(uri.toString()) // Load the actual download URL
                                    .placeholder(R.drawable.ic_launcher_background) // Placeholder (replace with your own)
                                    .error(R.drawable.ic_launcher_foreground) // Error image (replace with your own)
                                    .into(holder.imageU);
                        }
                    }).addOnFailureListener(exception -> {
                        // Handle any errors getting the download URL
                        Log.e("FirebaseStorage", "Failed to get download URL for: " + imageUrl + " Error: " + exception.getMessage());
                        holder.imageU.setImageResource(R.drawable.ic_launcher_foreground); // Show an error image
                    });
                } catch (IllegalArgumentException e) {
                    Log.e("FirebaseStorage", "Invalid gs:// URL format: " + imageUrl, e);
                    holder.imageU.setImageResource(R.drawable.ic_launcher_foreground);
                }
            } else {
                // If it's already an http(s):// URL, load directly
                Glide.with(context)
                        .load(imageUrl)
                        .placeholder(R.drawable.ic_launcher_background)
                        .error(R.drawable.ic_launcher_foreground)
                        .into(holder.imageU);
            }
        } else {
            holder.imageU.setImageDrawable(null); // Clear image if no URL
            // Or set a default placeholder like: holder.imageU.setImageResource(R.drawable.default_news_image);
        }
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    // ViewHolder class to hold references to the views in each item layout
    public static class cardholder extends RecyclerView.ViewHolder {
        TextView title, content, date; // Added date TextView
        ImageView imageU;

        public cardholder(@NonNull View itemView) {
            super(itemView);
            // Corrected IDs to match card.xml
            title = itemView.findViewById(R.id.titleText1);
            content = itemView.findViewById(R.id.descText1);
            imageU = itemView.findViewById(R.id.eventImage1);
            date = itemView.findViewById(R.id.dateText1);
        }
    }
}