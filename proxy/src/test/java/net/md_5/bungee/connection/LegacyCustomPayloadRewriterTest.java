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
}
