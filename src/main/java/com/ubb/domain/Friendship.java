package com.ubb.domain;

public class Friendship {
    private Long id1;
    private Long id2;

    public Friendship(Long id1, Long id2) {
        this.id1 = id1;
        this.id2 = id2;

    }
    public Long getId1() {return id1;}
    public Long getId2() {return id2;}


}
