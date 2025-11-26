package com.example.pokewatchlist2;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.os.AsyncTask;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import com.androidnetworking.AndroidNetworking;
import com.androidnetworking.common.ANRequest;
import com.androidnetworking.common.Priority;
import com.androidnetworking.error.ANError;
import com.androidnetworking.interfaces.ParsedRequestListener;

import java.io.InputStream;
import java.net.URL;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    EditText pokeET;
    ListView pokeList;
    ArrayList<String> watchlist = new ArrayList<String>();
    ArrayAdapter<String> adapter;
    TextView nameLabel, numberTV, weightTV, heightTV, xpTV, moveTV, abilityTV;
    ImageView pokeImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        AndroidNetworking.initialize(getApplicationContext());
        setContentView(R.layout.activity_main);

        pokeET = findViewById(R.id.pokeET);
        pokeList = findViewById(R.id.pokeList);
        pokeImage = findViewById(R.id.pokeImage);

        nameLabel = findViewById(R.id.nameLabel);
        numberTV = findViewById(R.id.numberTV);
        weightTV = findViewById(R.id.weightTV);
        heightTV = findViewById(R.id.heightTV);
        xpTV = findViewById(R.id.xpTV);
        moveTV = findViewById(R.id.moveTV);
        abilityTV = findViewById(R.id.abilityTV);

        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, watchlist);
        pokeList.setAdapter(adapter);

        clickSearch();
        clickListItem();
    }

// search click
    private void clickSearch() {
        Button searchB = findViewById(R.id.searchButton);
        searchB.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input = pokeET.getText().toString().trim().toLowerCase();
                if (TextUtils.isEmpty(input)) {
                    Toast.makeText(MainActivity.this, "Enter a Pokémon name or ID!",
                            Toast.LENGTH_SHORT).show();
                    return;
                }

                if (!input.matches("\\d+") && !input.matches("[a-zA-Z\\-]+")) {
                    Toast.makeText(MainActivity.this, "Invalid Pokémon name or ID!",
                            Toast.LENGTH_SHORT).show();
                    return;
                }
                makeRequest(input);
                pokeET.getText().clear();
            }
        });
    }

// listview click
    private void clickListItem() {
        pokeList.setOnItemClickListener(new AdapterView.OnItemClickListener() {
            @Override
            public void onItemClick(AdapterView<?> parent, View view, int position, long id) {
                String item = watchlist.get(position);

                String[] parts = item.split(" - ");
                if (parts.length > 1) {
                    makeRequest(parts[1]);
                }
            }
        });
    }

//web api stuff (from class)
    private void makeRequest(String name) {
        ANRequest req = AndroidNetworking.get("https://pokeapi.co/api/v2/pokemon/{name}")
                .addPathParameter("name", name)
                .setPriority(Priority.LOW)
                .build();

        req.getAsObject(Pokemon.class, new ParsedRequestListener<Pokemon>() {
            @Override
            public void onResponse(Pokemon poke) {
                if (poke == null) return;

                //values for poke
                nameLabel.setText(poke.getName());
                numberTV.setText(String.valueOf(poke.getId()));
                weightTV.setText(String.valueOf(poke.getWeight()));
                heightTV.setText(String.valueOf(poke.getHeight()));
                xpTV.setText(String.valueOf(poke.getBase_experience()));

                if (poke.getMoves().size() > 0) {
                    moveTV.setText(poke.getMoves().get(0).getMove().getName());
                }

                if (poke.getAbilities().size() > 0) {
                    abilityTV.setText(poke.getAbilities().get(0).getAbility().getName());
                }

                // download sprite
                new DownloadImageTask(pokeImage)
                        .execute(poke.getSprites().getFront_default());

                // add to watchlist
                String item = poke.getId() + " - " + poke.getName();
                if (!watchlist.contains(item)) {
                    watchlist.add(item);
                    adapter.notifyDataSetChanged();
                }
            }

            @Override
            public void onError(ANError anError) {
                Toast.makeText(MainActivity.this,
                        "Pokémon not found!", Toast.LENGTH_LONG).show();
            }
        });
    }

// image stuff (from class)
    private static class DownloadImageTask extends AsyncTask<String, Void, Bitmap> {
        ImageView bmImage;

        public DownloadImageTask(ImageView bmImage) {
            this.bmImage = bmImage;
        }

        @Override
        protected Bitmap doInBackground(String... urls) {
            String urlDisplay = urls[0];
            Bitmap image = null;
            try {
                InputStream in = new URL(urlDisplay).openStream();
                image = BitmapFactory.decodeStream(in);
            } catch (Exception e) {
                e.printStackTrace();
            }
            return image;
        }

        @Override
        protected void onPostExecute(Bitmap result) {
            bmImage.setImageBitmap(result);
        }
    }
}
