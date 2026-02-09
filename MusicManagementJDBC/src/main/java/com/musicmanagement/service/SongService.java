package com.musicmanagement.service;

import java.util.List;

import com.musicmanagement.dto.Song;

public interface SongService {
    public String addSong(Song song);
    public Song getSongById(int song_id);
    public List<Song> getAllSongs();
    public String updateSong(Song song);
    public String deleteSong(int song_id);
}
