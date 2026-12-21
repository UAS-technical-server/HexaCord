package net.md_5.bungee.protocol.packet;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.md_5.bungee.protocol.ProtocolConstants;
import org.junit.Assert;
import org.junit.Test;

public class LoginTest
{

    @Test
    public void testGtnh1_7_10DimensionRoundTrip()
    {
        Login outbound = createLogin( 180 );
        ByteBuf buf = Unpooled.buffer();
        try
        {
            outbound.write( buf, ProtocolConstants.Direction.TO_CLIENT, ProtocolConstants.MINECRAFT_1_7_6 );

            Login inbound = new Login();
            inbound.read( buf, ProtocolConstants.Direction.TO_CLIENT, ProtocolConstants.MINECRAFT_1_7_6 );

            Assert.assertEquals( 180, inbound.getDimension() );
            Assert.assertFalse( buf.isReadable() );
        } finally
        {
            buf.release();
        }
    }

    @Test
    public void testVanilla1_7_10DimensionWithoutTrailer()
    {
        ByteBuf buf = Unpooled.buffer();
        try
        {
            buf.writeInt( 42 );
            buf.writeByte( 0 );
            buf.writeByte( -1 );
            buf.writeByte( 2 );
            buf.writeByte( 20 );
            writeString( buf, "default" );

            Login inbound = new Login();
            inbound.read( buf, ProtocolConstants.Direction.TO_CLIENT, ProtocolConstants.MINECRAFT_1_7_6 );

            Assert.assertEquals( -1, inbound.getDimension() );
            Assert.assertFalse( buf.isReadable() );
        } finally
        {
            buf.release();
        }
    }

    private static Login createLogin(int dimension)
    {
        Login login = new Login();
        login.setEntityId( 42 );
        login.setGameMode( (short) 0 );
        login.setDimension( dimension );
        login.setDifficulty( (short) 2 );
        login.setMaxPlayers( 20 );
        login.setLevelType( "default" );
        return login;
    }

    private static void writeString(ByteBuf buf, String value)
    {
        Login.writeString( value, buf );
    }
}
