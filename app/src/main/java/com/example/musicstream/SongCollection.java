package com.example.musicstream;

public class SongCollection {

    public Song songs[] = new Song[4];

    public SongCollection() {
        //variables start with lowercase
        Song billieJean = new Song("S1001", "BillieJean", "Michael Jackson",
                "https://p.scdn.co/mp3-preview/ba296db19f4186e2afdb3722e676d52df423cc4b?cid=2afe87a64b0042dabf51f37318616965",
                8.03, R.drawable.billie_jean);
        Song wonderWall = new Song("S1002", "WonderWall", "Oasis",
                "https://p.scdn.co/mp3-preview/51fe5f9383a662f8b50caf8a0dfe1d577a43e93f?cid=2afe87a64b0042dabf51f37318616965",
                4.32, R.drawable.wonder_wall);
        Song oneLastTime = new Song("S1003", "OneLastTime", "Summer Salt",
                "https://p.scdn.co/mp3-preview/4b3040464019a643c078b5bb26f1878acfef2f82?cid=2afe87a64b0042dabf51f37318616965",
                3.63, R.drawable.one_last_time);
        Song 君の知らない物語 = new Song("S1004", "君の知らない物語", "Supercell",
                "https://p.scdn.co/mp3-preview/dea73d4773b1ce434a7a81b9492829009fc9f0af?cid=2afe87a64b0042dabf51f37318616965,",
                5.66, R.drawable.b_picture);
        //insert variables to array
        songs[0] = billieJean;
        songs[1] = wonderWall;
        songs[2] = oneLastTime;
        songs[3] = 君の知らない物語;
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
    public Song SearchById(String Id){
        for (int song = 0; song < songs.length; song++) {
            Song tempSong = songs[song];
            if (tempSong.getId().equals(Id)){return tempSong; }

        }
        return null;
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