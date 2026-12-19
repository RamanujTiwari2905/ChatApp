package com.ramanuj.chatapp_backend.entity;

import com.ramanuj.chatapp_backend.enums.ConversationType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "conversations")
@Getter
@Setter
@NoArgsConstructor
public class Conversation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ConversationType type;

    // Only for GROUP conversations.
    @Column(length = 100)
    private String name;

    // Only for DIRECT chats, e.g. "12_47". Unique, so one direct chat per pair.
    @Column(name = "direct_key", unique = true, length = 50)
    private String directKey;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "created_by")
    private User createdBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    // Plain id, not a relationship, to avoid a circular foreign key with messages.
    @Column(name = "last_message_id")
    private Long lastMessageId;

    @PrePersist
    void onCreate() {
        this.createdAt = Instant.now();
    }

    public static String buildDirectKey(Long userIdA, Long userIdB) {
        return Math.min(userIdA, userIdB) + "_" + Math.max(userIdA, userIdB);
    }
}