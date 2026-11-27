package com.mycompany.openlive;

import dev.onvoid.webrtc.client.*;
import java.net.URI;
import java.util.Scanner;
import java.util.concurrent.atomic.AtomicReference;
import org.java_websocket.client.WebSocketClient;
import org.java_websocket.handshake.ServerHandshake;

public class ChatPeer {

    static WebSocketClient socket;

    public static void main(String[] args) throws Exception {
        // o primeiro argumento define o papel: "polite" ou qualquer outra palavra
        boolean polite = args.length > 0 && args[0].equals("polite");

        try (WebRtc rtc = WebRtc.builder().audio(AudioMode.HEADLESS).build()) {

            Peer peer = rtc.createPeer(PeerOptions.builder()
                    .name(polite ? "educado" : "iniciador")
                    .iceServer("stun:stun.l.google.com:19302")
                    .polite(polite)
                    .signaling(message -> socket.send(message.toJson()))
                    .build());

            socket = new WebSocketClient(new URI("ws://localhost:8080")) {
                @Override
                public void onOpen(ServerHandshake h) {
                    System.out.println("Conectado ao servidor de sinalização");
                }

                @Override
                public void onMessage(String text) {
                    peer.signal(SignalMessage.fromJson(text));
                }

                @Override
                public void onClose(int code, String reason, boolean remote) {
                    System.out.println("Servidor de sinalização desconectou");
                }

                @Override
                public void onError(Exception e) {
                    e.printStackTrace();
                }
            };
            socket.connectBlocking();

            peer.onStateChange(state -> System.out.println("Estado da conexão: " + state));

            AtomicReference<DataChannel> chat = new AtomicReference<>();

            // canal aberto pelo outro lado
            peer.onChannel(channel -> {
                chat.set(channel);
                channel.onMessage(m -> System.out.println("Amigo: " + m.text()));
            });

            // quem não é "polite" abre o canal, e isso dispara a negociação
            if (!polite) {
                DataChannel channel = peer.createChannel("chat");
                chat.set(channel);
                channel.onMessage(m -> System.out.println("Amigo: " + m.text()));
            }

            peer.whenConnected().join();
            System.out.println("Conectado! Digite mensagens (linha vazia para sair):");

            Scanner in = new Scanner(System.in);
            while (in.hasNextLine()) {
                String line = in.nextLine();
                if (line.isBlank()) break;
                DataChannel channel = chat.get();
                if (channel != null) channel.send(line);
            }
        }
        socket.close();
        System.exit(0);
    }
}