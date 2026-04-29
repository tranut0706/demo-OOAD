package com.ooad.appointmentmanagement.entity;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Entity
@Table(name = "group_meetings")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class GroupMeeting {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToMany
    @JoinTable(
        name = "group_meeting_participants",
        joinColumns = @JoinColumn(name = "group_meeting_id"),
        inverseJoinColumns = @JoinColumn(name = "user_id")
    )
    private List<User> participants;

    @OneToMany(mappedBy = "groupMeeting", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Appointment> appointments;

    // Method to add participant to group meeting
    public void ThemParticipant(User user) {
        if (this.participants == null) {
            this.participants = new java.util.ArrayList<>();
        }
        if (!this.participants.contains(user)) {
            this.participants.add(user);
        }
    }

    // Method to check name and duration validity
    public boolean CheckNameandDuration(String name, String duration) {
        // Check if name is not empty and duration is valid format
        if (name == null || name.trim().isEmpty()) {
            return false;
        }
        
        try {
            // Parse duration (expected format: "HH:mm" or total minutes as integer)
            Integer.parseInt(duration);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
