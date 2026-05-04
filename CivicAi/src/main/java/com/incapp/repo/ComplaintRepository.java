package com.incapp.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.incapp.entity.Complaint;

@Repository
public interface ComplaintRepository extends JpaRepository<Complaint, Long> {

//    List<Complaint> findByUserId(Long userId);

    List<Complaint> findByStatus(String status);

    List<Complaint> findByDepartment(String department);

    List<Complaint> findByOfficerId(Long officerId);

	List<Complaint> findByCitizenEmail(String citizenEmail);
	
	@Query("SELECT c FROM Complaint c LEFT JOIN FETCH c.updates WHERE c.id = :id")
    Complaint findByIdWithUpdates(@Param("id") Long id);

    @Query("SELECT DISTINCT c FROM Complaint c LEFT JOIN FETCH c.updates")
    List<Complaint> findAllWithUpdates();
}
