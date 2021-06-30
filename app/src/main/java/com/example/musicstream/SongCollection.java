package com.example.musicstream;

public class SongCollection {

    private Song songs[] = new Song[2];

    public SongCollection() {
        //variables start with lowercase
        Song billieJean = new Song("S1001", "BillieJean", "Michael Jackson",
                "https://p.scdn.co/mp3-preview/ba296db19f4186e2afdb3722e676d52df423cc4b?cid=2afe87a64b0042dabf51f37318616965",
                8.03, R.drawable.billie_jean);
        Song wonderWall = new Song("S1002", "WonderWall", "Oasis",
                "https://p.scdn.co/mp3-preview/51fe5f9383a662f8b50caf8a0dfe1d577a43e93f?cid=2afe87a64b0042dabf51f37318616965",
                4.32, R.drawable.wonder_wall);
        //insert variables to array
        songs[0] = billieJean;
        songs[1] = wonderWall;
    }

    public Song getCurrentSong(int currentSongId) {
        return songs[currentSongId];
    }


    public int SearchSongById(String id) {
        for (int index = 0; index < songs.length; index++) {
            Song tempSong = songs[index];
            if (tempSong.getId().equals(id)) {
                return index;
            }
        }
        return -1;
    }
    //return song = 0 for loop
    public int getNextSong(int currentSongIndex) {
        if (currentSongIndex >= songs.length-1) {
            return currentSongIndex;
        }
        else {
            return currentSongIndex +1;
        }
    }
    public int getPrevSong(int currentSongIndex) {
        if(currentSongIndex <= 0 ) {
            return currentSongIndex;
        }
        else {
            return currentSongIndex-1;
        }
    }
}