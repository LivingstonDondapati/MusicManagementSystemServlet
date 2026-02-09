package com.musicmanagement.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

import com.musicmanagement.dto.Song;
import com.musicmanagement.factories.ConnectionFactory;

public class SongDaoImpl implements SongDao {

	@Override
	public String save(Song song) {
		String status = "failure";
		String sql = "insert into songs (song_id, title, artist, album, duration, genre) values (?,?,?,?,?,?)";
		try {
			if (findById(song.getSong_id()) == null) {
				try (Connection con = ConnectionFactory.getConnection();
						PreparedStatement ps = con.prepareStatement(sql)) {
					ps.setInt(1, song.getSong_id());
					ps.setString(2, song.getTitle());
					ps.setString(3, song.getArtist());
					ps.setString(4, song.getAlbum());
					ps.setFloat(5, song.getDuration());
					ps.setString(6, song.getGenre());
					if (ps.executeUpdate() == 1) {
						status = "success";
					}
				}
			} else {
				status = "existed";
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return status;
	}

	@Override
	public Song findById(int song_id) {
		Song song = null;
		try (Connection con = ConnectionFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("select*from songs where song_id=?")) {
			ps.setInt(1, song_id);
			try (ResultSet rs = ps.executeQuery()) {
				if (rs.next()) {
					song = new Song();
					song.setSong_id(rs.getInt("song_id"));
					song.setTitle(rs.getString("title"));
					song.setArtist(rs.getString("artist"));
					song.setAlbum(rs.getString("album"));
					song.setDuration(rs.getFloat("duration"));
					song.setGenre(rs.getString("genre"));
				}
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return song;
	}

	@Override
	public List<Song> findAll() {
		List<Song> songs = new ArrayList<>();
		try (Connection con = ConnectionFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("select*from songs");
				ResultSet rs = ps.executeQuery()) {
			while (rs.next()) {
				Song song = new Song();
				song.setSong_id(rs.getInt("song_id"));
				song.setTitle(rs.getString("title"));
				song.setArtist(rs.getString("artist"));
				song.setAlbum(rs.getString("album"));
				song.setDuration(rs.getFloat("duration"));
				song.setGenre(rs.getString("genre"));
				songs.add(song);
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return songs;
	}

	@Override
	public String update(Song song) {
		String status = "failure";
		try (Connection con = ConnectionFactory.getConnection();
				PreparedStatement ps = con.prepareStatement(
						"update songs set title=?,artist=?,album=?,duration=?,genre=? where song_id=?")) {
			ps.setString(1, song.getTitle());
			ps.setString(2, song.getArtist());
			ps.setString(3, song.getAlbum());
			ps.setFloat(4, song.getDuration());
			ps.setString(5, song.getGenre());
			ps.setInt(6, song.getSong_id());
			if (ps.executeUpdate() == 1) {
				status = "success";
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return status;
	}

	@Override
	public String deleteById(int song_id) {
		String status = "failure";
		try (Connection con = ConnectionFactory.getConnection();
				PreparedStatement ps = con.prepareStatement("delete from songs where song_id=?")) {
			ps.setInt(1, song_id);
			if (ps.executeUpdate() == 1) {
				status = "success";
			}
		} catch (Exception e) {
			e.printStackTrace();
		}
		return status;
	}
}
