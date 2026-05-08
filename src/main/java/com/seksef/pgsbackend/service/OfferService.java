package com.seksef.pgsbackend.service;

import com.seksef.pgsbackend.dto.request.CreateOfferRequest;
import com.seksef.pgsbackend.dto.response.OfferResponse;
import com.seksef.pgsbackend.entity.CompanyProfile;
import com.seksef.pgsbackend.entity.InternshipOffer;
import com.seksef.pgsbackend.entity.User;
import com.seksef.pgsbackend.enums.OfferStatus;
import com.seksef.pgsbackend.exception.BadRequestException;
import com.seksef.pgsbackend.exception.ResourceNotFoundException;
import com.seksef.pgsbackend.repository.CompanyProfileRepository;
import com.seksef.pgsbackend.repository.InternshipOfferRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OfferService {

    private final InternshipOfferRepository offerRepository;
    private final CompanyProfileRepository companyProfileRepository;

    public List<OfferResponse> getAllActiveOffers() {
        return offerRepository.findByStatus(OfferStatus.ACTIVE)
                .stream().map(this::toResponse).toList();
    }

    public OfferResponse getOfferById(Long id) {
        return toResponse(findOffer(id));
    }

    public List<OfferResponse> getOffersByCompany(User user) {
        CompanyProfile company = getCompanyProfile(user);
        return offerRepository.findByCompany(company)
                .stream().map(this::toResponse).toList();
    }

    @Transactional
    public OfferResponse createOffer(CreateOfferRequest request, User user) {
        CompanyProfile company = getCompanyProfile(user);
        InternshipOffer offer = InternshipOffer.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .requiredSkills(request.getRequiredSkills())
                .domain(request.getDomain())
                .location(request.getLocation())
                .startDate(request.getStartDate())
                .endDate(request.getEndDate())
                .durationMonths(request.getDurationMonths())
                .company(company)
                .build();
        return toResponse(offerRepository.save(offer));
    }

    @Transactional
    public OfferResponse updateOffer(Long id, CreateOfferRequest request, User user) {
        InternshipOffer offer = findOffer(id);
        validateOwnership(offer, user);

        offer.setTitle(request.getTitle());
        offer.setDescription(request.getDescription());
        offer.setRequiredSkills(request.getRequiredSkills());
        offer.setDomain(request.getDomain());
        offer.setLocation(request.getLocation());
        offer.setStartDate(request.getStartDate());
        offer.setEndDate(request.getEndDate());
        offer.setDurationMonths(request.getDurationMonths());
        return toResponse(offerRepository.save(offer));
    }

    @Transactional
    public void closeOffer(Long id, User user) {
        InternshipOffer offer = findOffer(id);
        validateOwnership(offer, user);
        offer.setStatus(OfferStatus.CLOSED);
        offerRepository.save(offer);
    }

    @Transactional
    public void deleteOffer(Long id, User user) {
        InternshipOffer offer = findOffer(id);
        validateOwnership(offer, user);
        offerRepository.delete(offer);
    }

    private InternshipOffer findOffer(Long id) {
        return offerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Offer not found: " + id));
    }

    private CompanyProfile getCompanyProfile(User user) {
        return companyProfileRepository.findByUser(user)
                .orElseThrow(() -> new ResourceNotFoundException("Company profile not found"));
    }

    private void validateOwnership(InternshipOffer offer, User user) {
        if (!offer.getCompany().getUser().getId().equals(user.getId())) {
            throw new BadRequestException("You do not own this offer");
        }
    }

    public OfferResponse toResponse(InternshipOffer offer) {
        return OfferResponse.builder()
                .id(offer.getId())
                .title(offer.getTitle())
                .description(offer.getDescription())
                .requiredSkills(offer.getRequiredSkills())
                .domain(offer.getDomain())
                .location(offer.getLocation())
                .startDate(offer.getStartDate())
                .endDate(offer.getEndDate())
                .durationMonths(offer.getDurationMonths())
                .status(offer.getStatus())
                .companyName(offer.getCompany().getCompanyName())
                .companyId(offer.getCompany().getId())
                .createdAt(offer.getCreatedAt())
                .build();
    }
}
