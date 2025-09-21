package lk.cmb.myapplication;

import android.os.Bundle;
import android.util.Log; // Make sure Log is imported
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment; // Correct base class

import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;

public class fragment_academic extends Fragment { // Extends Fragment

    private RecyclerView recyclerView;
    private ArrayList<card> list;
    private adapter adapter;
    private DatabaseReference databaseReference;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.activity_fragment_academic, container, false);

        recyclerView = view.findViewById(R.id.recyclerView);
        recyclerView.setHasFixedSize(true);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));

        list = new ArrayList<>();
        adapter = new adapter(getContext(), list);
        recyclerView.setAdapter(adapter);

        // Reference the "academic" node under "news" in your Firebase Realtime Database
        databaseReference = FirebaseDatabase.getInstance().getReference("news").child("academic");

        // Add a ValueEventListener to fetch data in real-time
        databaseReference.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                list.clear(); // Clear existing data to avoid duplicates
                for (DataSnapshot dataSnapshot : snapshot.getChildren()) {
                    // Get each news item and add to the list
                    card newsCard = dataSnapshot.getValue(card.class);
                    if (newsCard != null) {
                        list.add(newsCard);
                    }
                }
                adapter.notifyDataSetChanged(); // Notify adapter that data has changed
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                // Handle errors
                Toast.makeText(getContext(), "Failed to load academic news: " + error.getMessage(), Toast.LENGTH_SHORT).show();
                Log.e("FirebaseData", "Failed to load academic news.", error.toException());
            }
        });

        return view;
    }
}