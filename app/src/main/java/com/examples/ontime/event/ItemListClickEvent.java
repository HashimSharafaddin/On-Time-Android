package com.examples.ontime.event;


public class ItemListClickEvent {


    private int adapterPosition;

    public ItemListClickEvent(int adapterPosition) {

        this.adapterPosition = adapterPosition;
    }

    public void setAdapterPosition(int adapterPosition) {
        this.adapterPosition = adapterPosition;
    }

    public int getAdapterPosition() {
        return adapterPosition;
    }




}
