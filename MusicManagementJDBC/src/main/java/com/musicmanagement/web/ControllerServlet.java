package com.musicmanagement.web;

import java.io.IOException;
import java.io.PrintWriter;
import java.util.List;

import com.musicmanagement.dto.Song;
import com.musicmanagement.service.SongService;
import com.musicmanagement.service.SongServiceImpl;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@WebServlet("*.do")
public class ControllerServlet extends HttpServlet {
	private static final long serialVersionUID = 1L;
	SongService service = new SongServiceImpl();

	@Override
	protected void doGet(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		String uri = request.getRequestURI();
		response.setContentType("text/html");

		if (uri.endsWith("list.do")) {
			List<Song> songs = service.getAllSongs();
			printSongList(response.getWriter(), songs);
		} else if (uri.endsWith("edit.do")) {
			int songId = Integer.parseInt(request.getParameter("song_id"));
			Song song = service.getSongById(songId);
			if (song == null) {
				forward("/notexisted.html", request, response);
			} else {
				printEditForm(response.getWriter(), song);
			}
		}
	}

	@Override
	protected void doPost(HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		response.setContentType("text/html");
		String uri = request.getRequestURI();
		try (PrintWriter out = response.getWriter()) {
			if (uri.endsWith("add.do")) {
				Song song = parseSongFromRequest(request);
				String status = service.addSong(song);
				redirectToPage(status, request, response);
			} else if (uri.endsWith("search.do")) {
				int songId = Integer.parseInt(request.getParameter("song_id"));
				Song song = service.getSongById(songId);
				if (song == null) {
					forward("/notexisted.html", request, response);
				} else {
					printSongDetails(out, song);
				}
			} else if (uri.endsWith("delete.do")) {
				int songId = Integer.parseInt(request.getParameter("song_id"));
				String status = service.deleteSong(songId);
				redirectToPage(status, request, response);
			} else if (uri.endsWith("update.do")) {
				Song song = parseSongFromRequest(request);
				String status = service.updateSong(song);
				redirectToPage(status, request, response);
			}
		} catch (Exception e) {
			e.printStackTrace();
			try (PrintWriter out = response.getWriter()) {
				printError(out, e.getMessage());
			}
		}
	}

	private Song parseSongFromRequest(HttpServletRequest request) {
		int songId = Integer.parseInt(request.getParameter("song_id"));
		String title = request.getParameter("title");
		String artist = request.getParameter("artist");
		String album = request.getParameter("album");
		float duration = Float.parseFloat(request.getParameter("duration"));
		String genre = request.getParameter("genre");
		return new Song(songId, title, artist, album, duration, genre);
	}

	private void printSongList(PrintWriter out, List<Song> songs) {
		out.println("<!DOCTYPE html><html><head>");
		out.println("<meta charset='UTF-8'><title>Song Catalog</title>");
		out.println("<style>");
		out.println(
				"body{background:linear-gradient(135deg,#0a0a0a,#1a1a2e);color:white;font-family:'Segoe UI',sans-serif;padding:40px;}");
		out.println(
				".container{max-width:1200px;margin:0 auto;background:rgba(255,255,255,0.05);backdrop-filter:blur(20px);border-radius:20px;padding:40px;border:1px solid rgba(255,255,255,0.1);}");
		out.println(
				"h2{text-align:center;color:#F72585;font-size:2.5rem;margin-bottom:30px;text-shadow:0 0 20px #F72585;}");
		out.println(
				"table{width:100%;border-collapse:collapse;border-radius:15px;overflow:hidden;box-shadow:0 20px 40px rgba(0,0,0,0.3);}");
		out.println(
				"th{background:linear-gradient(45deg,#F72585,#B5179E);padding:20px;color:white;font-weight:600;text-align:left;}");
		out.println(
				"td{padding:18px;background:rgba(255,255,255,0.05);border-bottom:1px solid rgba(255,255,255,0.1);}");
		out.println("tr:hover{background:rgba(72,12,168,0.2);transform:scale(1.01);transition:0.3s;}");
		out.println(
				"a{color:#4CC9F0;text-decoration:none;font-weight:600;padding:8px 16px;border-radius:20px;border:1px solid #4CC9F0;transition:0.3s;}");
		out.println("a:hover{background:#4CC9F0;color:#0a0a0a;box-shadow:0 5px 15px rgba(76,201,240,0.4);}");
		out.println("</style></head><body>");
		out.println("<div class='container'>");
		if (songs == null || songs.isEmpty()) {
			out.println("<h2 style='color:#B5179E'>No Songs Found</h2>");
		} else {
			out.println("<h2>Song Catalog</h2>");
			out.println("<table>");
			out.println(
					"<tr><th>Song ID</th><th>Title</th><th>Artist</th><th>Album</th><th>Duration</th><th>Genre</th><th>Actions</th></tr>");
			for (Song song : songs) {
				out.println("<tr>");
				out.println("<td>" + song.getSong_id() + "</td>");
				out.println("<td>" + song.getTitle() + "</td>");
				out.println("<td>" + song.getArtist() + "</td>");
				out.println("<td>" + song.getAlbum() + "</td>");
				out.println("<td>" + song.getDuration() + " min</td>");
				out.println("<td>" + song.getGenre() + "</td>");
				out.println("<td>");
				out.println("<a href='edit.do?song_id=" + song.getSong_id() + "'>Edit</a> | ");
				out.println("<form action='delete.do' method='post' style='display:inline;'>");
				out.println("<input type='hidden' name='song_id' value='" + song.getSong_id() + "'>");
				out.println(
						"<input type='submit' value='Delete' style='background:#B5179E;border:none;color:white;padding:8px 16px;border-radius:20px;cursor:pointer;' onclick=\"return confirm('Delete this song?')\">");
				out.println("</form>");
				out.println("</td>");
				out.println("</tr>");
			}
			out.println("</table>");
		}
		out.println("<div style='text-align:center;margin-top:30px;'>");
		out.println("<a href='home.html' style='padding:15px 40px;font-size:1.2rem;'>← Back to Dashboard</a>");
		out.println("</div></div></body></html>");
	}

	private void printSongDetails(PrintWriter out, Song song) {
		out.println("<!DOCTYPE html><html><head>");
		out.println("<meta charset='UTF-8'><title>Song Details</title>");
		out.println(
				"<style>body{background:linear-gradient(135deg,#0a0a0a,#1a1a2e);color:white;font-family:'Segoe UI',sans-serif;padding:40px;}");
		out.println(
				".container{max-width:600px;margin:0 auto;background:rgba(255,255,255,0.05);backdrop-filter:blur(20px);border-radius:20px;padding:40px;border:1px solid rgba(255,255,255,0.1);}");
		out.println("h2{color:#4CC9F0;font-size:2rem;text-align:center;margin-bottom:30px;}");
		out.println("table{width:100%;}");
		out.println("th{color:#F72585;padding:15px 0;font-weight:600;} td{padding:15px 0;}");
		out.println("</style></head><body>");
		out.println("<div class='container'>");
		out.println("<h2>Song Details</h2>");
		out.println("<table>");
		out.println("<tr><th>Song ID:</th><td>" + song.getSong_id() + "</td></tr>");
		out.println("<tr><th>Title:</th><td>" + song.getTitle() + "</td></tr>");
		out.println("<tr><th>Artist:</th><td>" + song.getArtist() + "</td></tr>");
		out.println("<tr><th>Album:</th><td>" + song.getAlbum() + "</td></tr>");
		out.println("<tr><th>Duration:</th><td>" + song.getDuration() + " min</td></tr>");
		out.println("<tr><th>Genre:</th><td>" + song.getGenre() + "</td></tr>");
		out.println("</table>");
		out.println("<div style='text-align:center;margin-top:30px;'>");
		out.println(
				"<a href='home.html' style='padding:15px 40px;background:linear-gradient(45deg,#F72585,#B5179E);color:white;text-decoration:none;border-radius:25px;font-weight:600;'>← Back to Dashboard</a>");
		out.println("</div></div></body></html>");
	}

	private void printEditForm(PrintWriter out, Song song) {
		out.println("<!DOCTYPE html><html><head>");
		out.println("<meta charset='UTF-8'><title>Edit Song</title>");
		out.println(
				"<style>body{background:linear-gradient(135deg,#0a0a0a,#1a1a2e);color:white;font-family:'Segoe UI',sans-serif;min-height:100vh;display:flex;align-items:center;justify-content:center;padding:20px;}");
		out.println(
				".form-card{background:rgba(255,255,255,0.05);backdrop-filter:blur(20px);border:1px solid rgba(255,255,255,0.1);border-radius:25px;padding:50px;max-width:500px;width:100%;}");
		out.println("h2{color:#F72585;text-align:center;font-size:2rem;margin-bottom:40px;}");
		out.println(
				"input{width:100%;padding:18px;margin:15px 0;border:none;border-radius:15px;background:rgba(255,255,255,0.08);color:white;font-size:16px;box-sizing:border-box;}");
		out.println("input:focus{outline:none;box-shadow:0 0 20px rgba(247,37,133,0.3);}");
		out.println(
				"button{width:100%;padding:18px;background:linear-gradient(45deg,#F72585,#B5179E);color:white;border:none;border-radius:15px;font-size:18px;font-weight:600;cursor:pointer;margin-top:20px;transition:0.3s;}");
		out.println("button:hover{transform:translateY(-2px);box-shadow:0 15px 30px rgba(247,37,133,0.4);}");
		out.println("</style></head><body>");
		out.println("<div class='form-card'>");
		out.println("<h2>Edit Song</h2>");
		out.println("<form action='update.do' method='post'>");
		out.println("<input type='text' name='song_id' value='" + song.getSong_id() + "' readonly>");
		out.println("<input type='text' name='title' value='" + song.getTitle() + "' required>");
		out.println("<input type='text' name='artist' value='" + song.getArtist() + "' required>");
		out.println("<input type='text' name='album' value='" + song.getAlbum() + "' required>");
		out.println("<input type='text' name='duration' value='" + song.getDuration() + "' required>");
		out.println("<input type='text' name='genre' value='" + song.getGenre() + "' required>");
		out.println("<button type='submit'>Update Song</button>");
		out.println("</form></div></body></html>");
	}

	private void redirectToPage(String status, HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		switch (status.toLowerCase()) {
		case "success" -> forward("/success.html", request, response);
		case "failure" -> forward("/failure.html", request, response);
		case "existed" -> forward("/existed.html", request, response);
		default -> forward("/error.html", request, response);
		}
	}

	private void forward(String page, HttpServletRequest request, HttpServletResponse response)
			throws ServletException, IOException {
		RequestDispatcher rd = request.getRequestDispatcher(page);
		rd.forward(request, response);
	}

	private void printError(PrintWriter out, String message) {
		out.println(
				"<!DOCTYPE html><html><body style='background:#0a0a0a;color:#F72585;font-family:Segoe UI;padding:50px;text-align:center;font-size:1.5rem;'>");
		out.println("Error: " + message);
		out.println("<br><br><a href='home.html' style='color:#4CC9F0;font-size:1.2rem;'>← Back to Dashboard</a>");
		out.println("</body></html>");
	}
}
