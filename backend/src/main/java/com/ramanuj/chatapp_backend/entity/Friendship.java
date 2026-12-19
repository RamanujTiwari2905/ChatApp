package com.ramanuj.chatapp_backend.entity;

import com.ramanuj.chatapp_backend.enums.FriendshipStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "friendships",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_friendship_pair",
                columnNames = {"user_low_id", "user_high_id"}),
        indexes = {
                @Index(name = "idx_friendship_receiver_status", columnList = "receiver_id, status"),
                @Index(name = "idx_friendship_requester_status", columnList = "requester_id, status")
        })
@Getter
@Setter
@NoArgsConstructor
public class Friendship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "requester_id", nullable = false)
    private User requester;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "receiver_id", nullable = false)
    private User receiver;

    // Same two users in canonical order (smaller id first), unique together,
    // so A->B and B->A can never become two rows.
    @Column(name = "user_low_id", nullable = false)
    private Long userLowId;

    @Column(name = "user_high_id", nullable = false)
    private Long userHighId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private FriendshipStatus status;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "responded_at")
    private Instant respondedAt;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    /** Always use this instead of setting requester/receiver separately. */
    public void setParties(User requester, User receiver) {
        this.requester = requester;
        this.receiver = receiver;
        this.userLowId = Math.min(requester.getId(), receiver.getId());
        this.userHighId = Math.max(requester.getId(), receiver.getId());
    }
}
