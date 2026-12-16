package net.barribob.boss.packets

import net.barribob.boss.Mod
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.world.phys.Vec3

data class VoidLilyParticlePacket(val pos: Vec3, val dir : Vec3) : CustomPacketPayload {
    companion object {
        val ID: CustomPacketPayload.Type<VoidLilyParticlePacket> = CustomPacketPayload.Type(Mod.identifier("void_lily_pollen"))
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, VoidLilyParticlePacket> = StreamCodec.of(::encode, ::decode);

        private fun encode(buf: RegistryFriendlyByteBuf, packet: VoidLilyParticlePacket) {
            Vec3.STREAM_CODEC.encode(buf, packet.pos)
            Vec3.STREAM_CODEC.encode(buf, packet.dir)
        }
        private fun decode(buf: RegistryFriendlyByteBuf): VoidLilyParticlePacket {
            return VoidLilyParticlePacket(Vec3.STREAM_CODEC.decode(buf), Vec3.STREAM_CODEC.decode(buf))
        }
    }
    
    override fun type(): CustomPacketPayload.Type<VoidLilyParticlePacket> = ID
}
