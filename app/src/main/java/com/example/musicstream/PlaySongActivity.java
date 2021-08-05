package com.example.musicstream;

import androidx.appcompat.app.AppCompatActivity;

import android.content.Context;
import android.media.AudioManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.io.IOException;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class PlaySongActivity extends AppCompatActivity {
    private String title = "";
    private String artiste = "";
    private String fileLink = "";
    public int drawable;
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

    private EditText mEditTextInput;
    private Button mButtonSet;
    private TextView mTextViewCountDown;
    private Button mButtonStartPause;
    private Button mButtonReset;
    private CountDownTimer mCountDownTimer;
    private boolean mTimerRunning;
    private long mStartTimeInMillis;
    private long mTimeLeftInMillis = mStartTimeInMillis;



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

        mEditTextInput = findViewById(R.id.edit_text_input);
        mTextViewCountDown = findViewById(R.id.text_view_countdown);
        mButtonSet = findViewById(R.id.button_set);
        mButtonStartPause = findViewById(R.id.button_start_pause);
        mButtonReset = findViewById(R.id.button_reset);

        mButtonSet.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String input = mEditTextInput.getText().toString();
                if (input.length() == 0) {
                    Toast.makeText(PlaySongActivity.this, "Cannot be empty", Toast.LENGTH_SHORT).show();
                    return;
                }
                long miilisInput = Long.parseLong(input) * 60000;
                if (miilisInput == 0) {
                    Toast.makeText(PlaySongActivity.this, "Enter a positive number", Toast.LENGTH_SHORT).show();
                    return;
                }
                setTime(miilisInput);
                mEditTextInput.setText("");
            }
        });

        mButtonStartPause.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (mTimerRunning) {
                    pauseTimer();
                } else {
                    startTimer();
                }
            }
        });
        mButtonReset.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                resetTimer();
            }
        });
        updateCountDownText();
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
            //these two lines get the image art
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
            if (player.isPlaying()) {
                player.pause();
                btnPlayPause.setBackgroundResource(R.drawable.play);
                handler.removeCallbacks(p_bar);
            } else {
                player.start();
                btnPlayPause.setBackgroundResource(R.drawable.pause);
                handler.postDelayed(p_bar, 1000);
            }
        }

        private void gracefullyStopsWhenMusicEnds() {
            player.setOnCompletionListener(new MediaPlayer.OnCompletionListener() {
                @Override
                public void onCompletion(MediaPlayer mp) {
                    //line below was added
                    if (repeatFlag) {
                        playOrPauseMusic(null);
                    } else {
                        btnPlayPause.setBackgroundResource(R.drawable.play);
                        currentIndex = songCollection.getNextSong(currentIndex);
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

    private void setTime(long milliseconds) {
            mStartTimeInMillis = milliseconds;
            resetTimer();
    }

    private void startTimer() {
        mCountDownTimer = new CountDownTimer(mTimeLeftInMillis, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                mTimeLeftInMillis = millisUntilFinished;
                updateCountDownText();
            }
            @Override
            public void onFinish() {
                mTimerRunning = false;
                updateWatchInterface();
                if (player.isPlaying()) {
                    player.pause();
                    btnPlayPause.setBackgroundResource(R.drawable.play);
                    handler.removeCallbacks(p_bar);
                } else {
                    playOrPauseMusic(null);
                    handler.postDelayed(p_bar, 1000);
                }
            }
        }.start();
        mTimerRunning = true;
        updateWatchInterface();
    }
    private void pauseTimer() {
        mCountDownTimer.cancel();
        mTimerRunning = false;
        updateWatchInterface();
    }
    private void resetTimer() {
        mTimeLeftInMillis = mStartTimeInMillis;
        updateCountDownText();
        updateWatchInterface();
    }
    private void updateCountDownText() {
        int hours = (int) (mStartTimeInMillis / 1000) / 3600;
        int minutes = (int) ((mTimeLeftInMillis / 1000) % 3600) / 60;
        int seconds = (int) (mTimeLeftInMillis / 1000) % 60;
        String timeLeftFormatted;
        if (hours > 0) {
            timeLeftFormatted = String.format(Locale.getDefault(),
                    "%d%02d:%02d", hours, minutes, seconds);
        } else {
            timeLeftFormatted = String.format(Locale.getDefault(), "%02d:%02d", minutes, seconds);
        }
        mTextViewCountDown.setText(timeLeftFormatted);
    }
    private void updateWatchInterface() {
        if (mTimerRunning) {
            mEditTextInput.setVisibility(View.INVISIBLE);
            mButtonSet.setVisibility(View.INVISIBLE);
            mButtonReset.setVisibility(View.INVISIBLE);
            mButtonStartPause.setText("Pause");
        } else {
            mEditTextInput.setVisibility(View.VISIBLE);
            mButtonSet.setVisibility(View.VISIBLE);
            mButtonStartPause.setText("Start");
            if (mTimeLeftInMillis < 1000) {
                mButtonStartPause.setVisibility(View.INVISIBLE);
            } else {
                mButtonStartPause.setVisibility(View.VISIBLE);
            }
            if (mTimeLeftInMillis < mStartTimeInMillis) {
                mButtonReset.setVisibility(View.VISIBLE);
            } else {
                mButtonReset.setVisibility(View.INVISIBLE);
            }
        }
    }
}