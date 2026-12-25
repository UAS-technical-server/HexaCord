package net.md_5.bungee.forge;

import java.util.Map;
import net.md_5.bungee.BungeeCord;
import net.md_5.bungee.UserConnection;
import net.md_5.bungee.forge.ForgeLogger.LogDirection;
import net.md_5.bungee.netty.ChannelWrapper;
import net.md_5.bungee.protocol.ProtocolConstants;
import net.md_5.bungee.protocol.packet.PluginMessage;

/**
 * Handshake sequence manager for the Bungee - Forge Server (Downstream/Server
 * Connector) link. Modelled after the Forge implementation.
 */
public enum ForgeServerHandshakeState implements IForgeServerPacketHandler<ForgeServerHandshakeState>
{

    /**
     * Start the handshake.
     *
     */
    START
    {
        @Override
        public ForgeServerHandshakeState handle(PluginMessage message, ChannelWrapper ch)
        {
            ForgeLogger.logServer( LogDirection.RECEIVED, this.name(), message );
            ch.write( message );
            return this;
        }

        @Override
        public ForgeServerHandshakeState send(PluginMessage message, UserConnection con)
        {
            // Send custom channel registration. Send Hello.
            return HELLO;
        }
    },
    HELLO
    {

        @Override
        public ForgeServerHandshakeState handle(PluginMessage message, ChannelWrapper ch)
        {
            ForgeLogger.logServer( LogDirection.RECEIVED, this.name(), message );
            if ( message.getData()[0] == 1 ) // Client Hello
            {
                ch.write( message );
            }

            if ( message.getData()[0] == 2 ) // Client ModList
            {
                ch.write( message );
            }

            return this;
        }

        @Override
        public ForgeServerHandshakeState send(PluginMessage message, UserConnection con)
        {
            // Send Server Mod List.
            if ( message.getData().length > 0 && message.getData()[0] == 2 )
            {
                Map<String, String> serverMods = ForgeUtils.readModList( message );
                BungeeCord.getInstance().getLogger().info(
                        "Received Forge server mod list for " + con.getName()
                        + ": craftingtweaks=" + serverMods.get( "craftingtweaks" )
                        + ", mods=" + serverMods.size() );
            }
            return WAITINGCACK;
        }
    },
    WAITINGCACK
    {

        @Override
        public ForgeServerHandshakeState handle(PluginMessage message, ChannelWrapper ch)
        {
            ForgeLogger.logServer( LogDirection.RECEIVED, this.name(), message );
            ch.write( message );
            return this;
        }

        @Override
        public ForgeServerHandshakeState send(PluginMessage message, UserConnection con)
        {
            if ( message.getTag().equals( ForgeConstants.FML_HANDSHAKE_TAG )
                    && message.getData().length > 0 && message.getData()[0] == 3 )
            {
                con.getForgeClientHandler().setServerIdList( message );
                return this;
            }

            // Forge 1.7.10 can acknowledge the registry without a separate FORGE message.
            if ( isLegacyForge( con ) ? isHandshakeAck( message ) : message.getTag().equals( ForgeConstants.FORGE_REGISTER ) )
            {
                return COMPLETE;
            }

            return this;
        }
    },
    COMPLETE
    {

        @Override
        public ForgeServerHandshakeState handle(PluginMessage message, ChannelWrapper ch)
        {
            // Wait for ACK
            ForgeLogger.logServer( LogDirection.RECEIVED, this.name(), message );
            ch.write( message );
            return this;
        }

        @Override
        public ForgeServerHandshakeState send(PluginMessage message, UserConnection con)
        {
            // Send ACK
            return !isLegacyForge( con ) || isHandshakeAck( message ) ? DONE : this;
        }

    },
    /**
     * Handshake has been completed. Do not respond to any more handshake
     * packets.
     */
    DONE
    {

        @Override
        public ForgeServerHandshakeState handle(PluginMessage message, ChannelWrapper ch)
        {
            // RECEIVE 2 ACKS
            ForgeLogger.logServer( LogDirection.RECEIVED, this.name(), message );
            ch.write( message );
            return this;
        }

        @Override
        public ForgeServerHandshakeState send(PluginMessage message, UserConnection con)
        {
            // Packets should never make it here but if they ever do, pass everything to client
            ForgeLogger.logServer( LogDirection.SENDING, this.name(), message );
            con.unsafe().sendPacket( message );
            return this;
        }
    };

    private static boolean isLegacyForge(UserConnection con)
    {
        return con.getPendingConnection().getVersion() == ProtocolConstants.MINECRAFT_1_7_6;
    }

    private static boolean isHandshakeAck(PluginMessage message)
    {
        return message.getTag().equals( ForgeConstants.FML_HANDSHAKE_TAG )
                && message.getData().length >= 2 && message.getData()[0] == -1;
    }
}
