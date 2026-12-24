package net.md_5.bungee.connection;

import net.md_5.bungee.protocol.packet.PluginMessage;
import org.junit.Assert;
import org.junit.Test;

public class LegacyCustomPayloadRewriterTest
{

    @Test
    public void rewritesEveryExactOccurrenceAtAnyOffset()
    {
        byte[] data = new byte[]
        {
            0, 0, 0, 0, 42, 9, 7, 0, 0, 0, 42, 1, 2, 0, 0, 0, 42
        };
        PluginMessage message = new PluginMessage( "advBackpackChan", data, false );

        Assert.assertEquals( 3, LegacyCustomPayloadRewriter.rewriteEntityId( message, 42, 7 ) );
        Assert.assertArrayEquals(
                new byte[]
                {
                    0, 0, 0, 0, 7, 9, 7, 0, 0, 0, 7, 1, 2, 0, 0, 0, 7
                },
                message.getData() );
    }

    @Test
    public void leavesOtherValuesAndControlChannelsUntouched()
    {
        byte[] data = new byte[]
        {
            0, 0, 0, 0, 42, 0, 0, 0, 43
        };
        PluginMessage custom = new PluginMessage( "custom", data.clone(), false );
        Assert.assertEquals( 1, LegacyCustomPayloadRewriter.rewriteEntityId( custom, 42, 7 ) );
        Assert.assertArrayEquals(
                new byte[]
                {
                    0, 0, 0, 0, 7, 0, 0, 0, 43
                },
                custom.getData() );

        PluginMessage handshake = new PluginMessage( "FML|HS", data.clone(), false );
        Assert.assertEquals( 0, LegacyCustomPayloadRewriter.rewriteEntityId( handshake, 42, 7 ) );
        Assert.assertArrayEquals( data, handshake.getData() );

        PluginMessage sameId = new PluginMessage( "custom", data.clone(), false );
        Assert.assertEquals( 0, LegacyCustomPayloadRewriter.rewriteEntityId( sameId, 42, 42 ) );
        Assert.assertArrayEquals( data, sameId.getData() );
    }

    @Test
    public void doesNotRewindBytesWrittenDuringReplacement()
    {
        // After 0x00000105 becomes 0x00000001, bytes 1..4 would look like
        // another 0x00000105 without the forward-only scan.
        byte[] data = new byte[]
        {
            0, 0, 1, 5, 5
        };
        PluginMessage message = new PluginMessage( "custom", data.clone(), false );

        Assert.assertEquals( 1, LegacyCustomPayloadRewriter.rewriteEntityId( message, 0x105, 1 ) );
        Assert.assertArrayEquals(
                new byte[]
                {
                    0, 0, 0, 1, 5
                },
                message.getData() );
    }

    @Test
    public void treatsBothDirectionsAsSimpleIdSubstitution()
    {
        byte[] data = new byte[]
        {
            9, 0, 0, 0, 7, 8, 0, 0, 0, 7, 6
        };

        PluginMessage serverbound = new PluginMessage( "custom", data.clone(), false );
        Assert.assertEquals( 2, LegacyCustomPayloadRewriter.rewriteEntityId( serverbound, 7, 42 ) );
        Assert.assertArrayEquals(
                new byte[]
                {
                    9, 0, 0, 0, 42, 8, 0, 0, 0, 42, 6
                },
                serverbound.getData() );

        Assert.assertEquals( 2, LegacyCustomPayloadRewriter.rewriteEntityId( serverbound, 42, 7 ) );
        Assert.assertArrayEquals( data, serverbound.getData() );
    }

    @Test
    public void skipsAllForgeAndVanillaControlChannelFamilies()
    {
        byte[] data = new byte[]
        {
            0, 0, 0, 42
        };
        String[] channels =
        {
            "FML", "FML|HS", "FML|future", "REGISTER", "UNREGISTER", "MC|Brand", "BungeeCord"
        };

        for ( String channel : channels )
        {
            PluginMessage message = new PluginMessage( channel, data.clone(), false );
            Assert.assertEquals( channel, 0, LegacyCustomPayloadRewriter.rewriteEntityId( message, 42, 7 ) );
            Assert.assertArrayEquals( channel, data, message.getData() );
        }
    }
}
