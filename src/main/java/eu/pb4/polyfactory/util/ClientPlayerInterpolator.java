package eu.pb4.polyfactory.util;

import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientboundPlayerPositionPacket;
import net.minecraft.network.protocol.game.ClientboundTeleportEntityPacket;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.entity.PositionMoveRotation;
import net.minecraft.world.entity.Relative;
import net.minecraft.world.phys.Vec3;

import java.util.*;
import java.util.concurrent.locks.LockSupport;

public class ClientPlayerInterpolator {
    private static final int MULTIPLIER = 5;
    private static final long SLEEP_NANOS = 1000_000_000 / (20 * MULTIPLIER);

    private static final Map<UUID, State> STATE = Collections.synchronizedMap(new HashMap<>());

    public static void interpolateTo(ServerPlayer player, Vec3 deltaPos, float rotY, float rotX) {
        var state = STATE.get(player.getUUID());
        if (state == null) {
            return;
        }

        var packet = new ClientboundPlayerPositionPacket(player.getId(),
                //player.connection.send(new (player.getId(),
                new PositionMoveRotation(deltaPos.scale(1d / MULTIPLIER), Vec3.ZERO, rotY / MULTIPLIER, rotX / MULTIPLIER),
                Relative.ALL//, false
        );

        synchronized (state) {
            state.scheduledPackets.add(new Repetitions(packet, MULTIPLIER));
        }
    }

    public static void setup() {
        Thread thread = new Thread(ClientPlayerInterpolator::interpolatorLoop);
        thread.setName("PolyFactory Interpolator");
        thread.setDaemon(true);
        thread.setPriority(Thread.MIN_PRIORITY);
        thread.start();

        ServerPlayConnectionEvents.INIT.register((listener, server) -> {
            STATE.put(listener.player.getUUID(), new State(listener, new ArrayDeque<>()));
        });

        ServerPlayConnectionEvents.DISCONNECT.register((listener, server) -> {
            STATE.remove(listener.player.getUUID());
        });
    }

    private static void interpolatorLoop() {
        while (true) {
            long nanos = System.nanoTime();
            synchronized (STATE) {
                for (var state : STATE.values()) {
                    if (state.scheduledPackets().isEmpty()) {
                        continue;
                    }

                    synchronized (state) {
                        if (state.scheduledPackets().isEmpty()) {
                            continue;
                        }
                        var peek = state.scheduledPackets.peek();
                        state.listener.send(peek.packet);
                        if (--peek.amount == 0) {
                            state.scheduledPackets.poll();
                        }
                    }
                }
            }
            LockSupport.parkNanos(SLEEP_NANOS - System.nanoTime() + nanos);
        }
    }

    private record State(ServerGamePacketListenerImpl listener, Queue<Repetitions> scheduledPackets) { }

    private static final class Repetitions {
        final Packet<?> packet;
        int amount;

        public Repetitions(Packet<?> packet, int amount) {
            this.packet = packet;
            this.amount = amount;
        }
    }
}
