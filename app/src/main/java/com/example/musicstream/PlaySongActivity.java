package com.example.musicstream;

import androidx.appcompat.app.AppCompatActivity;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PlaySongActivity extends AppCompatActivity {
    private String title = "";
    private String artiste = "";
    private String fileLink = "";
    private int drawable;
    private int currentIndex = -1;

    private MediaPlayer player = new MediaPlayer();
    private Button btnPlayPause = null;
    private SongCollection songCollection = new SongCollection();
    private SongCollection originalSongCollection = new SongCollection();

    List<Song> shuffleList = Arrays.asList(songCollection.songs);


    Button repeatBtn;
    Button shuffleBtn;
    Boolean repeatFlag = false;
    Boolean shuffleFlag = false;


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_play_song);
        btnPlayPause = findViewById(R.id.btnPlayPause);
        Bundle songData = this.getIntent().getExtras();
        currentIndex = songData.getInt("index");
        Log.d("temasek", "Retrieve position is: " + currentIndex);
        displaySongBasedOnIndex(currentIndex);
        playSong(fileLink);

        repeatBtn = findViewById(R.id.repeatBtn);
        shuffleBtn = findViewById(R.id.shuffleBtn);
    }

    public void displaySongBasedOnIndex(int selectedIndex)
    {
        Song song = songCollection.getCurrentSong(currentIndex);
        title = song.getTitle();
        artiste = song.getArtist();
        fileLink = song.getFileLink();
        drawable = song.getDrawable();
        TextView txtTitle = findViewById(R.id.txtSongTitle);
        txtTitle.setText(title);
        TextView txtArtiste = findViewById(R.id.txtArtist);
        txtArtiste.setText(artiste);
        ImageView iCoverArt = findViewById(R.id.imgCoverArt);
        iCoverArt.setImageResource(drawable);
    }
    public void playSong(String songUrl)
    {
        try {
            player.reset();
            player.setDataSource(songUrl);
            player.prepare();
            player.start();
            gracefullyStopsWhenMusicEnds();
            btnPlayPause.setText("Pause");
            setTitle(title);
        }  catch (IOException e) {
            e.printStackTrace();
        }
    }
    //control or adjust the play/pause button
    public void playOrPauseMusic(View view) {
        if (player.isPlaying()) { //if player is playing
            player.pause();
            btnPlayPause.setTag("PLAY");
        } else {
            player.start();
            btnPlayPause.setText("PAUSE");
        }
    }
    //makes the song stop playing and changes the pause button to a play button
    //makes the song start playing and changes the play button to a pause button
    private void gracefullyStopsWhenMusicEnds() {
        player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
            @Override
            public void onCompletion(MediaPlayer mp) {
                Toast.makeText(getBaseContext(), "The song had ended and the onCompleteListener is activated\n"
                + "The button text is changed to 'play'", Toast.LENGTH_LONG).show();
                //line below was added
                if (repeatFlag)
                {
                    playOrPauseMusic(null);
                }
                else {
                    btnPlayPause.setText("PLAY");
                    // two lines below could be an error beware lol
                    displaySongBasedOnIndex(currentIndex);
                    playSong(fileLink);

                }
            }
        });
    }
    //plays the next song
    public void playNext(View view) {
        currentIndex = songCollection.getNextSong(currentIndex);
        Toast.makeText(this, "After clicking playNext.\nthe current index of this song\n" +
                "in the SongCollection array is now :" + currentIndex, Toast.LENGTH_LONG).show();
        Log.d("temasek", "After playNext. the index is now :" + currentIndex);
        //an error was here
        displaySongBasedOnIndex(currentIndex);
        playSong(fileLink);
    }
    //plays the previous song
    public void playPrevious(View view) {
        currentIndex = songCollection.getPrevSong(currentIndex);
        Toast.makeText(this, "After clicking playPrevious.\nthe current index of this song\n" +
                "in the SongCollection array is now :" + currentIndex, Toast.LENGTH_LONG).show();
        Log.d("temasek", "After playPrevious. the index is now :" + currentIndex);
        //an error was here
        displaySongBasedOnIndex(currentIndex);
        playSong(fileLink);
    }
    @Override
    public void onBackPressed() {
        super.onBackPressed();
        player.release();
    }
    public void repeatSong(View view) {
        if (repeatFlag) {
            repeatBtn.setBackgroundResource(R.drawable.repeat_sign_transparent_2);
        }
        else {
            repeatBtn.setBackgroundResource(R.drawable.repeat_sign);
        }
        repeatFlag = !repeatFlag;
    }
    public void shuffleSong(View view) {
        if (shuffleFlag) {
            shuffleBtn.setBackgroundResource(R.drawable.shuffle_sign_transparent_2);
            songCollection = new SongCollection();
        }
        else {
            shuffleBtn.setBackgroundResource(R.drawable.shuffle_sign);
            Collections.shuffle(shuffleList);
            shuffleList.toArray(songCollection.songs);
        }
        shuffleFlag = !shuffleFlag;
    }
}
