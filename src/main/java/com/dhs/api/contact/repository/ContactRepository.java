package com.dhs.api.contact.repository;

import com.dhs.api.contact.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ContactRepository extends JpaRepository<Contact, UUID> {

    List<Contact> findAllByUserId(UUID userId);

    long countByUserId(UUID userId);
}
