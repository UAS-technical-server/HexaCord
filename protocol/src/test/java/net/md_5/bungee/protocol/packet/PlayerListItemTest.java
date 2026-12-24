package net.md_5.bungee.protocol.packet;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.md_5.bungee.protocol.ProtocolConstants;
import org.junit.Assert;
import org.junit.Test;

public class PlayerListItemTest
{

    @Test
    public void legacyRemovePacketUsesDisplayName()
    {
        PlayerListItem.Item item = new PlayerListItem.Item();
        item.setUuid( java.util.UUID.randomUUID() );
        item.setUsername( "Alice" );
        item.setDisplayName( "Alice" );

        PlayerListItem packet = new PlayerListItem();
        packet.setAction( PlayerListItem.Action.REMOVE_PLAYER );
        packet.setItems( new PlayerListItem.Item[]
        {
            item
        } );

        ByteBuf buf = Unpooled.buffer();
        try
        {
            packet.write( buf, ProtocolConstants.Direction.TO_CLIENT, ProtocolConstants.MINECRAFT_1_7_6 );
            PlayerListItem decoded = new PlayerListItem();
            decoded.read( buf, ProtocolConstants.Direction.TO_CLIENT, ProtocolConstants.MINECRAFT_1_7_6 );
            Assert.assertEquals( PlayerListItem.Action.REMOVE_PLAYER, decoded.getAction() );
            Assert.assertEquals( "Alice", decoded.getItems()[0].getDisplayName() );
            Assert.assertEquals( "Alice", decoded.getItems()[0].getUsername() );
            Assert.assertEquals( 0, decoded.getItems()[0].getPing() );
        } finally
        {
            buf.release();
        }
    }
}
