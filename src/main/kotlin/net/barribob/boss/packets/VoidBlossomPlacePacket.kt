package net.barribob.boss.packets

import net.barribob.boss.Mod
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.phys.Vec3

data class VoidBlossomPlacePacket(val pos: Vec3) : CustomPacketPayload {
    companion object {
        val ID: CustomPacketPayload.Type<VoidBlossomPlacePacket> = CustomPacketPayload.Type(Mod.identifier("void_blossom_place"))
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, VoidBlossomPlacePacket> = StreamCodec.of(::encode, ::decode);

        private fun encode(buf: RegistryFriendlyByteBuf, packet: VoidBlossomPlacePacket) {
            Vec3.STREAM_CODEC.encode(buf, packet.pos)
        }
        private fun decode(buf: RegistryFriendlyByteBuf): VoidBlossomPlacePacket {
            return VoidBlossomPlacePacket(Vec3.STREAM_CODEC.decode(buf))
        }
    }
    
    override fun type(): CustomPacketPayload.Type<VoidBlossomPlacePacket> = ID
}
