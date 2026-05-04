package com.incapp.entity;

import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "complaint_updates")
public class ComplaintUpdate {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "complaint_id")
    private Complaint complaint;

    @Column(columnDefinition = "TEXT")
    private String remark;

    @Column(nullable = true , columnDefinition = "longblob")
    private byte[] photo1;
	
	@Column(nullable = true , columnDefinition = "longblob")
    private byte[] photo2;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Column
    private LocalDate expected;
}
