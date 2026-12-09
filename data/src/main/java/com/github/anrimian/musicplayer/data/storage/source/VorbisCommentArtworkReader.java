package com.github.anrimian.musicplayer.data.storage.source;

import java.io.File;
import java.io.RandomAccessFile;
import java.util.ArrayList;
import java.util.List;

import javax.annotation.Nullable;

/**
 * Reads cover art from the Vorbis comment of an Ogg container (Opus and Vorbis).
 *
 * Android's MediaMetadataRetriever does not return the embedded picture for Ogg/Opus files, and the
 * tag library used for the other formats does not open that container either, so the artwork has to
 * be taken from the METADATA_BLOCK_PICTURE (or the older COVERART) comment directly.
 */
public final class VorbisCommentArtworkReader {

    private static final int MAX_COMMENT_HEADER_BYTES = 8 * 1024 * 1024;
    private static final int MAX_PAGES_TO_SCAN = 64;
    private static final int PICTURE_TYPE_FRONT_COVER = 3;

    private VorbisCommentArtworkReader() {
    }

    /**
     * @return image bytes of the first front cover, or null when the file carries none or is not
     * an Ogg stream.
     */
    @Nullable
    public static byte[] readArtwork(@Nullable File file) {
        if (file == null || !file.isFile()) {
            return null;
        }
        try (RandomAccessFile access = new RandomAccessFile(file, "r")) {
            byte[] commentPacket = findCommentPacket(access);
            if (commentPacket == null) {
                return null;
            }
            return readArtworkFromCommentPacket(commentPacket);
        } catch (Throwable ignored) {
            return null;
        }
    }

    // region container

    /**
     * Walks the Ogg pages of the first logical stream and returns its second packet, which is the
     * comment header (OpusTags for Opus, the vorbis comment header for Vorbis).
     */
    @Nullable
    private static byte[] findCommentPacket(RandomAccessFile access) throws Exception {
        byte[] header = new byte[27];
        byte[] segmentTable = new byte[255];
        java.io.ByteArrayOutputStream packet = new java.io.ByteArrayOutputStream();
        long serial = -1;
        int packets = 0;
        int pages = 0;
        long offset = 0;
        long length = access.length();

        while (offset + 27 <= length && pages < MAX_PAGES_TO_SCAN) {
            access.seek(offset);
            access.readFully(header);
            if (header[0] != 'O' || header[1] != 'g' || header[2] != 'g' || header[3] != 'S') {
                return null;
            }
            long pageSerial = readInt(header, 14) & 0xFFFFFFFFL;
            int segments = header[26] & 0xFF;
            access.readFully(segmentTable, 0, segments);
            long bodyOffset = offset + 27 + segments;
            long bodyLength = 0;
            for (int i = 0; i < segments; i++) {
                bodyLength += segmentTable[i] & 0xFF;
            }
            if (bodyOffset + bodyLength > length) {
                return null;
            }
            if (serial == -1) {
                serial = pageSerial;
            }
            if (pageSerial == serial) {
                long position = bodyOffset;
                for (int i = 0; i < segments; i++) {
                    int segment = segmentTable[i] & 0xFF;
                    byte[] chunk = new byte[segment];
                    access.seek(position);
                    access.readFully(chunk);
                    position += segment;
                    packet.write(chunk, 0, segment);
                    if (packet.size() > MAX_COMMENT_HEADER_BYTES) {
                        return null;
                    }
                    if (segment < 255) {
                        packets++;
                        if (packets == 2) {
                            return packet.toByteArray();
                        }
                        packet.reset();
                    }
                }
            }
            offset = bodyOffset + bodyLength;
            pages++;
        }
        return null;
    }

    // endregion

    // region comment packet

    @Nullable
    private static byte[] readArtworkFromCommentPacket(byte[] packet) {
        int position;
        if (startsWith(packet, "OpusTags")) {
            position = 8;
        } else if (packet.length > 7 && packet[0] == 3 && startsWith(packet, 1, "vorbis")) {
            position = 7;
        } else {
            return null;
        }
        int vendorLength = readInt(packet, position);
        position += 4;
        if (vendorLength < 0 || position + vendorLength + 4 > packet.length) {
            return null;
        }
        position += vendorLength;
        int commentCount = readInt(packet, position);
        position += 4;
        if (commentCount < 0) {
            return null;
        }

        List<byte[]> pictures = new ArrayList<>();
        byte[] legacyCover = null;
        for (int i = 0; i < commentCount; i++) {
            if (position + 4 > packet.length) {
                break;
            }
            int commentLength = readInt(packet, position);
            position += 4;
            if (commentLength < 0 || position + commentLength > packet.length) {
                break;
            }
            String comment = new String(packet, position, commentLength, java.nio.charset.StandardCharsets.UTF_8);
            position += commentLength;

            int separator = comment.indexOf('=');
            if (separator <= 0) {
                continue;
            }
            String key = comment.substring(0, separator).toUpperCase(java.util.Locale.US);
            String value = comment.substring(separator + 1);
            if ("METADATA_BLOCK_PICTURE".equals(key)) {
                byte[] block = decodeBase64(value);
                if (block != null) {
                    pictures.add(block);
                }
            } else if ("COVERART".equals(key) && legacyCover == null) {
                legacyCover = decodeBase64(value);
            }
        }

        byte[] frontCover = null;
        byte[] firstPicture = null;
        for (byte[] block : pictures) {
            byte[] image = readFirstPicture(block, PICTURE_TYPE_FRONT_COVER);
            if (image != null && frontCover == null) {
                frontCover = image;
            }
            byte[] any = readFirstPicture(block, -1);
            if (any != null && firstPicture == null) {
                firstPicture = any;
            }
        }
        if (frontCover != null) {
            return frontCover;
        }
        if (firstPicture != null) {
            return firstPicture;
        }
        return legacyCover;
    }

    /**
     * Parses FLAC picture blocks and returns the image data of the first block of the wanted type,
     * or of the first block when {@code wantedType} is negative.
     */
    @Nullable
    private static byte[] readFirstPicture(byte[] block, int wantedType) {
        int position = 0;
        while (position + 8 <= block.length) {
            int type = readIntBig(block, position);
            position += 4;
            int mimeLength = readIntBig(block, position);
            position += 4;
            if (mimeLength < 0 || position + mimeLength > block.length) {
                return null;
            }
            position += mimeLength;
            if (position + 4 > block.length) {
                return null;
            }
            int descriptionLength = readIntBig(block, position);
            position += 4;
            if (descriptionLength < 0 || position + descriptionLength > block.length) {
                return null;
            }
            position += descriptionLength;
            if (position + 20 > block.length) {
                return null;
            }
            position += 16; // width, height, colour depth, colour count
            int dataLength = readIntBig(block, position);
            position += 4;
            if (dataLength < 0 || position + dataLength > block.length) {
                return null;
            }
            if (wantedType < 0 || type == wantedType) {
                byte[] data = new byte[dataLength];
                System.arraycopy(block, position, data, 0, dataLength);
                return data.length == 0 ? null : data;
            }
            position += dataLength;
        }
        return null;
    }

    // endregion

    // region helpers

    private static boolean startsWith(byte[] data, String prefix) {
        return startsWith(data, 0, prefix);
    }

    private static boolean startsWith(byte[] data, int offset, String prefix) {
        if (data.length < offset + prefix.length()) {
            return false;
        }
        for (int i = 0; i < prefix.length(); i++) {
            if (data[offset + i] != (byte) prefix.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    /** Big endian, as used by FLAC picture blocks. */
    private static int readIntBig(byte[] data, int offset) {
        if (offset + 4 > data.length) {
            return -1;
        }
        return ((data[offset] & 0xFF) << 24)
                | ((data[offset + 1] & 0xFF) << 16)
                | ((data[offset + 2] & 0xFF) << 8)
                | (data[offset + 3] & 0xFF);
    }

    /** Little endian, as used by the Ogg container and the Vorbis comment header. */
    private static int readInt(byte[] data, int offset) {
        if (offset + 4 > data.length) {
            return -1;
        }
        return (data[offset] & 0xFF)
                | ((data[offset + 1] & 0xFF) << 8)
                | ((data[offset + 2] & 0xFF) << 16)
                | ((data[offset + 3] & 0xFF) << 24);
    }

    /**
     * Standard base64 with padding, tolerant to line breaks. Decoded here rather than with
     * android.util.Base64 so the reader stays testable on the JVM and usable on every API level.
     */
    @Nullable
    private static byte[] decodeBase64(String value) {
        int length = value.length();
        byte[] output = new byte[length * 3 / 4 + 3];
        int buffer = 0;
        int bits = 0;
        int written = 0;
        for (int i = 0; i < length; i++) {
            char c = value.charAt(i);
            int digit;
            if (c >= 'A' && c <= 'Z') {
                digit = c - 'A';
            } else if (c >= 'a' && c <= 'z') {
                digit = c - 'a' + 26;
            } else if (c >= '0' && c <= '9') {
                digit = c - '0' + 52;
            } else if (c == '+') {
                digit = 62;
            } else if (c == '/') {
                digit = 63;
            } else if (c == '=') {
                break;
            } else {
                continue; // whitespace and anything else
            }
            buffer = (buffer << 6) | digit;
            bits += 6;
            if (bits >= 8) {
                bits -= 8;
                output[written++] = (byte) ((buffer >> bits) & 0xFF);
            }
        }
        if (written == 0) {
            return null;
        }
        byte[] result = new byte[written];
        System.arraycopy(output, 0, result, 0, written);
        return result;
    }

    // endregion
}
