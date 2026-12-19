package com.ramanuj.chatapp_backend.entity;

import com.ramanuj.chatapp_backend.enums.MemberRole;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(
        name = "conversation_members",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_member_conversation_user",
                columnNames = {"conversation_id", "user_id"}),
        indexes = @Index(name = "idx_member_user", columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
public class ConversationMember {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "conversation_id", nullable = false)
    private Conversation conversation;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MemberRole role = MemberRole.MEMBER;

    @Column(name = "joined_at", nullable = false, updatable = false)
    private Instant joinedAt;

    // Messages with an id above this (not sent by you) are unread.
    @Column(name = "last_read_message_id")
    private Long lastReadMessageId;

    @PrePersist
    void onCreate() {
        this.joinedAt = Instant.now();
    }
}