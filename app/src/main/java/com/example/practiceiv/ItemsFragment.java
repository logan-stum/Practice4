package com.example.practiceiv;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class ItemsFragment extends Fragment {

    private EditText itemNameEditText;
    private Button addButton;
    private RecyclerView recyclerView;
    private ItemsAdapter adapter;
    private List<Item> itemList;
    private DatabaseReference mDatabase;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_items, container, false);

        itemNameEditText = view.findViewById(R.id.itemNameEditText);
        addButton = view.findViewById(R.id.addButton);
        recyclerView = view.findViewById(R.id.recyclerView);

        mDatabase = FirebaseDatabase.getInstance("https://practive-fd3f3-default-rtdb.firebaseio.com/").getReference("items");

        itemList = new ArrayList<>();
        adapter = new ItemsAdapter(itemList, item -> {
            mDatabase.child(item.getId()).removeValue();
        });

        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        recyclerView.setAdapter(adapter);

        addButton.setOnClickListener(v -> addItem());

        loadItems();

        return view;
    }

    private void addItem() {
        String name = itemNameEditText.getText().toString().trim();
        if (!TextUtils.isEmpty(name)) {
            String id = mDatabase.push().getKey();
            Item item = new Item(id, name, "");
            if (id != null) {
                mDatabase.child(id).setValue(item);
                itemNameEditText.setText("");
            }
        } else {
            Toast.makeText(getContext(), "Enter a name", Toast.LENGTH_SHORT).show();
        }
    }

    private void loadItems() {
        mDatabase.addValueEventListener(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                itemList.clear();
                for (DataSnapshot postSnapshot : snapshot.getChildren()) {
                    Item item = postSnapshot.getValue(Item.class);
                    itemList.add(item);
                }
                adapter.notifyDataSetChanged();
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                Toast.makeText(getContext(), "Failed to load items.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
