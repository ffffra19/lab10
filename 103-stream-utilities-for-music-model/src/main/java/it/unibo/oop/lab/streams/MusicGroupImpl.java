package it.unibo.oop.lab.streams;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.Set;
import java.util.function.Predicate;
import java.util.stream.Collector;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/**
 * This class implements the MusicGroup interface, representing a music group with albums and songs.
 */
public final class MusicGroupImpl implements MusicGroup {

    private final Map<String, Integer> albums = new LinkedHashMap<>();
    private final Set<Song> songs = new LinkedHashSet<>();

    @Override
    public void addAlbum(final String albumName, final int year) {
        this.albums.put(albumName, year);
    }

    @Override
    public void addSong(final String songName, final Optional<String> albumName, final double duration) {
        if (albumName.isPresent() && !this.albums.containsKey(albumName.get())) {
            throw new IllegalArgumentException("invalid album name");
        }
        this.songs.add(new MusicGroupImpl.Song(songName, albumName, duration));
    }

    @Override
    public Stream<String> orderedSongNames() {
        return songs.stream().map(x -> x.getSongName()).sorted();
    }

    @Override
    public Stream<String> albumNames() {
        return albums.keySet().stream().sorted();
    }

    @Override
    public Stream<String> albumInYear(final int year) {
        return albums
                .entrySet().stream()
                .filter(x -> x.getValue().equals(year))
                .map(y -> y.getKey());
    }

    private int countCondition(Predicate <? super Song> predicate) {
        return songs.stream()
                .filter(predicate)
                .mapToInt(x -> 1).sum();
    }

    private Predicate<Song> matchesAlbum(final String albumName) {
        return x -> Objects.equals(x.getAlbumName(), Optional.of(albumName));
    } 

    @Override
    public int countSongs(final String albumName) {
        return countCondition(matchesAlbum(albumName));
    }

    @Override
    public int countSongsInNoAlbum() {
        return countCondition(x -> x.getAlbumName().isEmpty());
    }

    @Override
    public OptionalDouble averageDurationOfSongs(final String albumName) {
        return songs.stream()
                .filter(matchesAlbum(albumName))
                .mapToDouble(x -> x.getDuration()).average();
    }

    @Override
    public Optional<String> longestSong() {
        return songs.stream()
                .max(Comparator.comparingDouble(Song::getDuration))
                .map(Song::getSongName);
    }

    @Override
    public Optional<String> longestAlbum() {
        return this.songs.stream()
                .filter(x -> x.getAlbumName().isPresent())
                .collect(Collectors.groupingBy(Song::getAlbumName, Collectors.summingDouble(Song::getDuration)))
                .entrySet().stream()
                .max(Comparator.comparingDouble(Entry::getValue))
                .flatMap(Entry::getKey);
    }

    private static final class Song {

        private final String songName;
        private final Optional<String> albumName;
        private final double duration;
        private int hash;

        Song(final String name, final Optional<String> album, final double len) {
            super();
            this.songName = name;
            this.albumName = album;
            this.duration = len;
        }

        String getSongName() {
            return songName;
        }

        Optional<String> getAlbumName() {
            return albumName;
        }

        double getDuration() {
            return duration;
        }

        @Override
        public int hashCode() {
            if (hash == 0) {
                hash = Objects.hash(songName, albumName, duration);
            }
            return hash;
        }

        @Override
        public boolean equals(final Object obj) {
            return obj instanceof Song other
                && albumName.equals(other.albumName)
                && songName.equals(other.songName)
                && duration == other.duration;
        }

        @Override
        public String toString() {
            return "Song [songName=" + songName + ", albumName=" + albumName + ", duration=" + duration + "]";
        }

    }

}
