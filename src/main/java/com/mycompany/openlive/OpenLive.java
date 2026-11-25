/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */

package com.mycompany.openlive;
import dev.onvoid.webrtc.client.*;


/**
 *
 * @author arthu
 */
public class OpenLive {

    public static void main(String[] args) {
        try (WebRtc rtc = WebRtc.builder().audio(AudioMode.HEADLESS).build()) {
            System.out.println("WebRTC carregado com sucesso!");

            Peer peer = rtc.createPeer(PeerOptions.builder()
                    .iceServer("stun:   stun.l.google.com:19302")
                    .signaling(message -> System.out.println("Sinalização: " + message.toJson()))
                    .build());

            System.out.println("Peer criado: " + peer);
        }
    }
}
