package org.ims.inventory.user.service;

import lombok.RequiredArgsConstructor;
import org.ims.inventory.common.exception.ResourceAlreadyExistsException;
import org.ims.inventory.common.exception.ResourceNotFoundException;
import org.ims.inventory.common.util.FieldNormalizer;
import org.ims.inventory.common.util.Validator;
import org.ims.inventory.user.dto.UserDTO.*;
import org.ims.inventory.user.domain.Counterparty;
import org.ims.inventory.user.repository.CounterpartyRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Service
@Validated
@RequiredArgsConstructor
public class CounterpartyService {

    private final CounterpartyRepository counterpartyRepository;

    @Transactional
    public CounterpartyResponse create(
            CounterpartyRequest dto
    ) {

        String firstName = FieldNormalizer.toSentenceCase(dto.firstName());
        String surname = FieldNormalizer.toSentenceCase(dto.surname());
        String city = FieldNormalizer.toSentenceCase(dto.city());
        String region = FieldNormalizer.toSentenceCase(dto.region());
        String district = FieldNormalizer.toSentenceCase(dto.district());

        if (counterpartyRepository.existsByEmailAddress(dto.emailAddress())) {
            throw new ResourceAlreadyExistsException(
                    String.format("Контрагент з адресою %s вже існує.", dto.emailAddress())
            );
        }

        Counterparty counterparty = new Counterparty(
                firstName,
                surname,
                dto.companyName(),
                dto.phoneNumber(),
                dto.emailAddress(),
                city,
                region,
                district,
                dto.postalCode(),
                dto.streetAddress()
        );

        counterpartyRepository.save(counterparty);

        return CounterpartyResponse.toResponse(counterparty);
    }

    @Transactional(readOnly = true)
    public CounterpartyResponse getCounterpartyById(
            Integer id
    ) {
        Validator.validateNumber(id);
        return counterpartyRepository.findById(id)
                .map(CounterpartyResponse::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Контрагента з ідентифікатором #%d не знайдено.", id)
                ));
    }

    @Transactional(readOnly = true)
    public List<CounterpartyResponse> getCounterparties() {
        return counterpartyRepository.findAll().stream()
                .map(CounterpartyResponse::toResponse)
                .toList();
    }

    @Transactional
    public CounterpartyResponse updateCounterparty(
            Integer id,
            CounterpartyRequest dto
    ) {
        Validator.validateNumber(id);

        String firstName = FieldNormalizer.toSentenceCase(dto.firstName());
        String surname = FieldNormalizer.toSentenceCase(dto.surname());
        String city = FieldNormalizer.toSentenceCase(dto.city());
        String region = FieldNormalizer.toSentenceCase(dto.region());
        String district = FieldNormalizer.toSentenceCase(dto.district());

        boolean isPerson = (firstName != null && !firstName.isBlank())
                || (surname != null && !surname.isBlank());
        boolean isCompany = dto.companyName() != null && !dto.companyName().isBlank();

        if (isPerson == isCompany) {
            throw new IllegalArgumentException(
                    "Необхідно вказати або фізичну особу, або компанію."
            );
        }

        Counterparty counterparty = counterpartyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Контрагента з ідентифікатором #%d не знайдено.", id)
                ));


        counterparty.setFullAddress(
                city,
                region,
                district,
                dto.postalCode(),
                dto.streetAddress()
        );

        counterparty.setCounterpartyName(
                firstName,
                surname,
                isPerson ? null : dto.companyName()
        );

        return CounterpartyResponse.toResponse(counterparty);
    }

    @Transactional
    public void deleteCounterparty(
            Integer id
    ) {
        Validator.validateNumber(id);

        Counterparty counterparty = counterpartyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        String.format("Контрагента з ідентифікатором #%d не знайдено.", id)
                ));

        counterpartyRepository.delete(counterparty);
    }
}
