package com.example.musicstream;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.View;

public class MainActivity extends AppCompatActivity {
    SongCollection songCollection = new SongCollection();

    @Override
    //code below creates the UI of activity_main.xml
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
    }
    public void sendDataToActivity(int index)
    {
        Intent intent = new Intent(this,PlaySongActivity.class);
        intent.putExtra("index", index); //a bag or key
        startActivity(intent);

    }
    public void handleSelection(View myView) {
        //gets the ID of the button
        String resourceId = getResources().getResourceEntryName(myView.getId());
        //for debugging
        Log.d("temasek", "The id of the pressed ImageButton is :" + resourceId);

        int currentArrayIndex = songCollection.SearchSongById(resourceId);
        sendDataToActivity(currentArrayIndex);
    }
}

//if everything does not reload again, go to tools > avd manager > wipe data > try again
// assignment = feature by feature (repeat, shuffle)
// 1 feature per a version
// final version with all features