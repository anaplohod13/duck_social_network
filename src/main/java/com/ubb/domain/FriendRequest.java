package com.ubb.domain;

public class FriendRequest {
    private Long id;
    private Long fromId;
    private Long toId;
    private RequestStatus status;

    public FriendRequest(Long id, Long fromId, Long toId, RequestStatus status) {
        if (id == null) throw new RuntimeException("Id null");
        if (fromId == null || toId == null) throw new RuntimeException("From/To null");
        if (status == null) throw new RuntimeException("Status null");
        this.id = id;
        this.fromId = fromId;
        this.toId = toId;
        this.status = status;
    }

    public Long getId() { return id; }
    public Long getFromId() { return fromId; }
    public Long getToId() { return toId; }
    public RequestStatus getStatus() { return status; }
    public void setStatus(RequestStatus status) { this.status = status; }
}
