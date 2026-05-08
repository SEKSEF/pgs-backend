package com.seksef.pgsbackend.repository;

import com.seksef.pgsbackend.entity.CompanyProfile;
import com.seksef.pgsbackend.entity.InternshipOffer;
import com.seksef.pgsbackend.enums.OfferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface InternshipOfferRepository extends JpaRepository<InternshipOffer, Long> {
    List<InternshipOffer> findByStatus(OfferStatus status);
    List<InternshipOffer> findByCompany(CompanyProfile company);
    List<InternshipOffer> findByCompanyAndStatus(CompanyProfile company, OfferStatus status);
    List<InternshipOffer> findByDomainContainingIgnoreCaseAndStatus(String domain, OfferStatus status);
}
