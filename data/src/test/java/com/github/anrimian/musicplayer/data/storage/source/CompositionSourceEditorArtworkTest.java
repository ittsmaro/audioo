package com.github.anrimian.musicplayer.data.storage.source;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.github.anrimian.musicplayer.data.storage.providers.music.SystemAudioCatalogProvider;
import com.github.anrimian.musicplayer.domain.models.composition.content.CompositionContentSource;

import org.junit.jupiter.api.Test;

import java.io.File;

/** The artwork path the offline build uses for a library composition. */
class CompositionSourceEditorArtworkTest {

    @Test
    void artworkOfAnOpusCompositionIsReadFromTheFile() {
        SystemAudioCatalogProvider musicProvider = mock(SystemAudioCatalogProvider.class);
        FileSourceProvider fileSourceProvider = mock(FileSourceProvider.class);
        ContentSourceHelper contentSourceHelper = mock(ContentSourceHelper.class);
        CompositionContentSource source = mock(CompositionContentSource.class);
        File file = new File("src/test/resources/test-opus-with-cover.ogg");
        when(contentSourceHelper.getAsFile(any())).thenReturn(file);

        CompositionSourceEditor editor = new CompositionSourceEditor(
                musicProvider,
                fileSourceProvider,
                contentSourceHelper
        );

        byte[] artwork = editor.getCompositionArtworkBinaryData(source).blockingGet();

        assertNotNull(artwork, "the offline build gets the embedded cover for an opus composition");
        assertEquals(204666, artwork.length);
    }
}
