package com.incapp.entity;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import lombok.Data;

@Entity
@Data
@Table(name = "complaints")
public class Complaint {
	@Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
	
	
	@Column(length = 200)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(length = 100)
    private String category;

    @Column(length = 50)
    private String priority;

    @Column(length = 50)
    private String status;
    
    @Column(length = 50)
    private String area;

    private Double latitude;

    private Double longitude;
    
    private String department;

	@Column(nullable = true , columnDefinition = "longblob")
    private byte[] photo1;
	
	@Column(nullable = true , columnDefinition = "longblob")
    private byte[] photo2;

    // Relationships

    @ManyToOne
    @JoinColumn(name = "citizen_email")
    private Citizen citizen;

    @ManyToOne
    @JoinColumn(name = "officer_id")
    private Officer officer;

    @Column(name = "created_at")
    private LocalDateTime createdAt;
    
    @OneToMany(mappedBy = "complaint", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @OrderBy("updatedAt DESC")
    private List<ComplaintUpdate> updates;

}
