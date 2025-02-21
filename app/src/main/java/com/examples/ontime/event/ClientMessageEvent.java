package com.examples.ontime.event;

import com.examples.ontime.nerwork.client.ClientMessage;

/**
 *  on 12/23/2024.
 */
public class ClientMessageEvent {

    ClientMessage clientMessage;

    public ClientMessageEvent(ClientMessage clientMessage) {
        this.clientMessage = clientMessage;
    }

    public ClientMessage getClientMessage() {
        return clientMessage;
    }

    public void setClientMessage(ClientMessage clientMessage) {
        this.clientMessage = clientMessage;
    }
}
