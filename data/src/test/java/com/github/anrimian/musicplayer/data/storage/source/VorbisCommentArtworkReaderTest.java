package com.github.anrimian.musicplayer.data.storage.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import java.io.File;

class VorbisCommentArtworkReaderTest {

    private static File resource(String name) {
        return new File("src/test/resources/" + name);
    }

    @Test
    void readsFrontCoverFromOpusVorbisComment() {
        byte[] artwork = VorbisCommentArtworkReader.readArtwork(resource("test-opus-with-cover.ogg"));

        assertNotNull(artwork, "the cover embedded in the OpusTags comment is returned");
        assertEquals(204666, artwork.length);
        assertEquals(0xFF, artwork[0] & 0xFF);
        assertEquals(0xD8, artwork[1] & 0xFF);
        assertEquals(0xFF, artwork[2] & 0xFF, "JPEG start of image");
        assertEquals(0xD9, artwork[artwork.length - 1] & 0xFF, "JPEG end of image");
        System.out.println("cover bytes " + artwork.length);
    }

    @Test
    void returnsNullForFormatsWithoutVorbisComments() {
        assertNull(VorbisCommentArtworkReader.readArtwork(resource("Back In Black.mp3")));
    }

    @Test
    void returnsNullForMissingFile() {
        assertNull(VorbisCommentArtworkReader.readArtwork(new File("src/test/resources/missing.ogg")));
        assertNull(VorbisCommentArtworkReader.readArtwork(null));
    }
}
