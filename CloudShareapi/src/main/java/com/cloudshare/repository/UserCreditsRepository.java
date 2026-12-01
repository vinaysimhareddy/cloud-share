package com.cloudshare.repository;

import java.util.Optional;
import org.springframework.data.mongodb.repository.MongoRepository;
import com.cloudshare.document.UserCredits;

public interface UserCreditsRepository extends MongoRepository<UserCredits, String> {
	Optional<UserCredits> findByClerkId(String clerkId);
	Boolean existsByClerkId(String clerkId);
}
