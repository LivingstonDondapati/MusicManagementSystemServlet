package com.musicmanagement.service;

import java.util.List;

import com.musicmanagement.dao.SongDao;
import com.musicmanagement.dao.SongDaoImpl;
import com.musicmanagement.dto.Song;

public class SongServiceImpl implements SongService {
    SongDao dao = new SongDaoImpl();

    @Override
    public String addSong(Song song) {
        return dao.save(song);
    }

    @Override
    public Song getSongById(int song_id) {
        return dao.findById(song_id);
    }

    @Override
    public List<Song> getAllSongs() {
        return dao.findAll();
    }

    @Override
    public String updateSong(Song song) {
        return dao.update(song);
    }

    @Override
    public String deleteSong(int song_id) {
        return dao.deleteById(song_id);
    }
}
