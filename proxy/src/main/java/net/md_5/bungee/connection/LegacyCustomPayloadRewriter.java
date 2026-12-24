package net.md_5.bungee.connection;

import java.util.Arrays;
import java.util.HashSet;
import java.util.Set;
import net.md_5.bungee.protocol.packet.PluginMessage;

/**
 * Rewrites embedded server-side player entity IDs in legacy Forge custom payloads.
 *
 * <p>Bungee's entity map only understands vanilla packets. Legacy Forge mods commonly put the local player's entity
 * ID into a custom payload; after a server switch the client player and each backend use different entity IDs, so
 * those packets otherwise refer to a non-existent entity. The payload has no generic field schema, so replacing each
 * exact big-endian occurrence in non-control payloads covers arbitrary mod schemas without per-mod patches. The same
 * transform is applied in both directions: backend-to-client translates the backend ID to the client ID, and
 * client-to-backend translates it back.</p>
 */
final class LegacyCustomPayloadRewriter
{

    private static final Set<String> CONTROL_CHANNELS = new HashSet<>( Arrays.asList(
            "FML|HS",
            "FML",
            "REGISTER",
            "UNREGISTER",
            "BungeeCord" ) );

    private LegacyCustomPayloadRewriter()
    {
    }

    static int rewriteEntityId(PluginMessage message, int fromEntityId, int toEntityId)
    {
        if ( fromEntityId == toEntityId || isControlChannel( message.getTag() ) )
        {
            return 0;
        }
        byte[] data = message.getData();
        int replacements = 0;
        for ( int offset = 0; offset <= data.length - 4; offset++ )
        {
            if ( readInt( data, offset ) != fromEntityId )
            {
                continue;
            }
            data[offset] = (byte) ( toEntityId >>> 24 );
            data[offset + 1] = (byte) ( toEntityId >>> 16 );
            data[offset + 2] = (byte) ( toEntityId >>> 8 );
            data[offset + 3] = (byte) toEntityId;
            replacements++;
            // Do not reinterpret bytes written during this pass as another old ID.
            offset += 3;
        }
        return replacements;
    }

    private static boolean isControlChannel(String channel)
    {
        return CONTROL_CHANNELS.contains( channel )
                || channel.startsWith( "FML" )
                || channel.startsWith( "MC|" );
    }

    private static int readInt(byte[] data, int offset)
    {
        return ( data[offset] & 0xFF ) << 24
                | ( data[offset + 1] & 0xFF ) << 16
                | ( data[offset + 2] & 0xFF ) << 8
                | data[offset + 3] & 0xFF;
    }
}
