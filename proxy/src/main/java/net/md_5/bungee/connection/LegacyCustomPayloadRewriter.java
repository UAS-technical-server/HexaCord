package net.md_5.bungee.connection;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.md_5.bungee.protocol.packet.PluginMessage;

/**
 * Rewrites embedded server-side player entity IDs in legacy Forge custom payloads.
 *
 * <p>Bungee's entity map only understands vanilla packets. GTNH mods commonly put the local player's server entity
 * ID into a custom payload; after a server switch the client player keeps its original client entity ID, so those
 * packets otherwise refer to a non-existent entity. The server entity ID is a unique 32-bit value, so replacing
 * every exact big-endian occurrence in non-control payloads covers arbitrary mod schemas without per-mod patches.</p>
 */
final class LegacyCustomPayloadRewriter
{

    private static final Set<String> CONTROL_CHANNELS = new HashSet<>( Arrays.asList(
            "FML|HS",
            "REGISTER",
            "UNREGISTER",
            "MC|Brand",
            "BungeeCord" ) );

    private LegacyCustomPayloadRewriter()
    {
    }

    static int rewriteEntityId(PluginMessage message, int serverEntityId, int clientEntityId)
    {
        if ( serverEntityId == clientEntityId || CONTROL_CHANNELS.contains( message.getTag() ) )
        {
            return 0;
        }
        byte[] data = message.getData();
        int replacements = 0;
        for ( int offset = 0; offset <= data.length - 4; offset++ )
        {
            if ( readInt( data, offset ) != serverEntityId )
            {
                continue;
            }
            data[offset] = (byte) ( clientEntityId >>> 24 );
            data[offset + 1] = (byte) ( clientEntityId >>> 16 );
            data[offset + 2] = (byte) ( clientEntityId >>> 8 );
            data[offset + 3] = (byte) clientEntityId;
            replacements++;
        }
        return replacements;
    }

    private static int readInt(byte[] data, int offset)
    {
        return ( data[offset] & 0xFF ) << 24
                | ( data[offset + 1] & 0xFF ) << 16
                | ( data[offset + 2] & 0xFF ) << 8
                | data[offset + 3] & 0xFF;
    }
}
