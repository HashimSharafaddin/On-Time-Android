package com.examples.ontime.event;

import com.examples.ontime.nerwork.server.HotspotResponse;


public class MessageFromServerEvent {

    HotspotResponse hotspotResponse;

    public MessageFromServerEvent(HotspotResponse hotspotResponse) {
        this.hotspotResponse = hotspotResponse;
    }

    public HotspotResponse getHotspotResponse() {
        return hotspotResponse;
    }

    public void setHotspotResponse(HotspotResponse hotspotResponse) {
        this.hotspotResponse = hotspotResponse;
    }
}
