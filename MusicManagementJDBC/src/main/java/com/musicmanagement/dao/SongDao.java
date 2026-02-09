package com.musicmanagement.dao;

import java.util.List;

import com.musicmanagement.dto.Song;

public interface SongDao {
    public String save(Song song);
    public Song findById(int song_id);
    public List<Song> findAll();
    public String update(Song song);
    public String deleteById(int song_id);
}
