package com.musicmanagement.dto;

public class Song {
	private int song_id;
	private String title;
	private String artist;
	private String album;
	private float duration;
	private String genre;

	public Song() {
	}

	public Song(int song_id, String title, String artist, String album, float duration, String genre) {
		this.song_id = song_id;
		this.title = title;
		this.artist = artist;
		this.album = album;
		this.duration = duration;
		this.genre = genre;
	}

	// All getters and setters
	public int getSong_id() {
		return song_id;
	}

	public void setSong_id(int song_id) {
		this.song_id = song_id;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public String getArtist() {
		return artist;
	}

	public void setArtist(String artist) {
		this.artist = artist;
	}

	public String getAlbum() {
		return album;
	}

	public void setAlbum(String album) {
		this.album = album;
	}

	public float getDuration() {
		return duration;
	}

	public void setDuration(float duration) {
		this.duration = duration;
	}

	public String getGenre() {
		return genre;
	}

	public void setGenre(String genre) {
		this.genre = genre;
	}
}

