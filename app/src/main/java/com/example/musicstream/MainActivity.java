package com.example.musicstream;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

public class MainActivity extends AppCompatActivity {
    SongCollection songCollection = new SongCollection();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
    public void sendDataToActivity(int index)
    {
        Intent intent = new Intent(this,PlaySongActivity.class);
        intent.putExtra("index", index); //a bag
        startActivity(intent);

    }
    public void handleSelection(View myView) {
        String resourceId = getResources().getResourceEntryName(myView.getId());
        Log.d("temasek", "The id of the pressed ImageButton is :" + resourceId);

        int currentArrayIndex = songCollection.SearchSongById(resourceId);
        sendDataToActivity(currentArrayIndex);
    }
}

//if everything does not reload again, go to tools > avd manager > wipe data > try again
// assignment = feature by feature (repeat, shuffle)
// 1 feature per a version
// final version with all features