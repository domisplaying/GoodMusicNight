package com.example.musicstream;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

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

    SeekBar seekbar;
    Handler handler = new Handler();
    SeekBar volumeBar;
    AudioManager audioManager;
    Handler handle = new Handler();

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
        displaySongBasedOnIndex(currentIndex);
        playSong(fileLink);

        //line below was added for volume
        volumeBar = findViewById(R.id.volumeBar);
        audioManager = (AudioManager) getApplicationContext().getSystemService(Context.AUDIO_SERVICE);
        volumeBar.setMax(audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        volumeBar.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
        int volumeMax = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
        int currentVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC);
        volumeBar.setMax(volumeMax);
        volumeBar.setProgress(currentVolume);
        volumeBar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                audioManager.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {

            }
        });
        seekbar = findViewById(R.id.seekBar);
        seekbar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {

            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) {

            }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) {
                if (player != null && player.isPlaying()) {
                    player.seekTo(seekBar.getProgress());
                }
            }
        });

        repeatBtn = findViewById(R.id.repeatBtn);
        shuffleBtn = findViewById(R.id.shuffleBtn);
    }

    //line below was added for seekbar
    Runnable p_bar = new Runnable() {
        @Override
        public void run() {
            if (player != null && player.isPlaying()) {
                seekbar.setMax(player.getDuration());
                seekbar.setProgress(player.getCurrentPosition());
            }
            handler.postDelayed(this, 1000);
        }

    };

        public void displaySongBasedOnIndex(int selectedIndex) {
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

        public void playSong(String songUrl) {
            try {
                player.reset();
                //line below for seekbar
                handler.removeCallbacks(p_bar);
                handler.postDelayed(p_bar, 1000);
                player.setDataSource(songUrl);
                player.prepare();
                player.start();
                gracefullyStopsWhenMusicEnds();
                btnPlayPause.setBackgroundResource(R.drawable.pause);
                setTitle(title);
            } catch (IOException e) {
                e.printStackTrace();
            }
        }

        //control or adjust the play/pause button
        public void playOrPauseMusic(View view) {
            if (player.isPlaying()) { //if player is playing
                player.pause();
                btnPlayPause.setBackgroundResource(R.drawable.play);
                handler.removeCallbacks(p_bar);
            } else {
                player.start();
                btnPlayPause.setBackgroundResource(R.drawable.pause);
                handler.postDelayed(p_bar, 1000);
            }
        }

        //makes the song stop playing and changes the pause button to a play button
        //makes the song start playing and changes the play button to a pause button
        private void gracefullyStopsWhenMusicEnds() {
            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    //line below was added
                    if (repeatFlag) {
                        playOrPauseMusic(null);
                    } else {
                        btnPlayPause.setBackgroundResource(R.drawable.play);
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
            //an error was here
            displaySongBasedOnIndex(currentIndex);
            playSong(fileLink);
        }

        //plays the previous song
        public void playPrevious(View view) {
            currentIndex = songCollection.getPrevSong(currentIndex);
            //an error was here
            displaySongBasedOnIndex(currentIndex);
            playSong(fileLink);
        }

        @Override
        public void onBackPressed() {
            super.onBackPressed();
            if (player != null) {
                handler.removeCallbacks(p_bar);
                player.stop();
                player.release();
                player = null;
            }
        }

        public void repeatSong(View view) {
            if (repeatFlag) {
                repeatBtn.setBackgroundResource(R.drawable.repeat_sign_transparent_2);
            } else {
                repeatBtn.setBackgroundResource(R.drawable.repeat_sign);
            }
            repeatFlag = !repeatFlag;
        }

        public void shuffleSong(View view) {
            if (shuffleFlag) {
                shuffleBtn.setBackgroundResource(R.drawable.shuffle_sign_transparent_2);
                songCollection = new SongCollection();
            } else {
                shuffleBtn.setBackgroundResource(R.drawable.shuffle_sign);
                Collections.shuffle(shuffleList);
                shuffleList.toArray(songCollection.songs);
            }
            shuffleFlag = !shuffleFlag;
        }
        public void buttonUp(View view) {
            audioManager.adjustVolume(AudioManager.ADJUST_RAISE, AudioManager.FLAG_PLAY_SOUND);
            volumeBar.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
        }
        public void buttonDown(View view) {
            audioManager.adjustVolume(AudioManager.ADJUST_LOWER, AudioManager.FLAG_PLAY_SOUND);
            volumeBar.setProgress(audioManager.getStreamVolume(AudioManager.STREAM_MUSIC));
        }
}