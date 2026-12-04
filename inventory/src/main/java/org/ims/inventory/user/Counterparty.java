package org.ims.inventory.entity.user;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.ims.inventory.common.util.Validator;

/**
 * Клас для створення екземпляра контрагенту з зазначенням інформації про ПІБ, компанію та адресу доставлення.
 */
@Entity
@Table(name = "counterparty")
@Getter @NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Counterparty {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id", nullable = false, updatable = false)
    private Integer id;

    @NotBlank
    @Size(max = 60)
    @Column(name = "first_name", length = 60)
    private String firstName;

    @NotBlank
    @Size(max = 60)
    @Column(name = "surname", length = 60)
    private String surname;

    @NotBlank
    @Size(max = 100)
    @Column(name = "company_name", length = 100)
    private String companyName;

    @Size(max = 20)
    @NotBlank
    @Column(name = "phone_number", length = 20)
    private String phoneNumber;

    @Size(max = 254)
    @NotNull @Email
    @Column(name = "email_address", length = 254)
    private String emailAddress;

    @Size(max = 60)
    @NotBlank
    @Column(name = "city", length = 60)
    private String city;

    @Size(max = 60)
    @NotBlank
    @Column(name = "region", length = 60)
    private String region;

    @Size(max = 60)
    @NotBlank
    @Column(name = "district", length = 60)
    private String district;

    @Size(max = 5)
    @NotBlank
    @Column(name = "postal_code", length = 5)
    private String postalCode;

    @Size(max = 100)
    @NotBlank
    @Column(name = "street_address", length = 100)
    private String streetAddress;

    /**
     * Конструктор ініціалізації екземпляра контрагента із зазначенням усіх обов'язкових полів.
     * @param firstName ім'я контрагента
     * @param surname прізвище контрагента
     * @param companyName назва компанії контрагента
     * @param phoneNumber номер телефону контрагента
     * @param emailAddress електронна пошта контрагента
     * @param city місто контрагента
     * @param region область контрагента
     * @param district район контрагента
     * @param postalCode поштовий індекс контрагента
     * @param streetAddress адреса контрагента
     */
    public Counterparty(
            String firstName,
            String surname,
            String companyName,
            String phoneNumber,
            String emailAddress,
            String city,
            String region,
            String district,
            String postalCode,
            String streetAddress
    ) {
        updateCounterpartyFields(firstName, surname, companyName);
        setContactFields(phoneNumber, emailAddress);
        setFullAddress(city, region, district, postalCode, streetAddress);
    }

    /**
     * Метод для зазначення деталей конкретного контрагента
     * @param firstName ім'я контрагента
     * @param surname прізвище контрагента
     * @param companyName назва компанії контрагента

     */
    private void updateCounterpartyFields(
            String firstName,
            String surname,
            String companyName
    ) {
        boolean isPerson = firstName != null && !firstName.isBlank() && surname != null && !surname.isBlank();
        boolean isCompany = companyName != null && !companyName.isBlank();

        if (isPerson == isCompany) {
            throw new IllegalArgumentException(
                    "Необхідно вказати або фізичну особу, або компанію."
            );
        }

        this.firstName = firstName;
        this.surname = surname;
        this.companyName = companyName;
    }

    /**
     * Метод для заповнення контактної інформації контрагента
     * @param phoneNumber номер телефону контрагента
     * @param emailAddress електронна пошта контрагента
     */
    private void setContactFields(String phoneNumber, String emailAddress) {
       updatePhoneNumber(phoneNumber);
       updateEmailAddress(emailAddress);
    }

    /**
     * Метод для встановлення номера телефону контрагента.
     * @param phoneNumber новий номер телефона контрагента
     */
    private void updatePhoneNumber(String phoneNumber) {
        if (!Validator.isValidPhoneNumber(phoneNumber)) {
            throw new IllegalArgumentException(
                    "Помилка: Номер телефону не відповідає допустимому формату."
            );
        }

        this.phoneNumber = phoneNumber;
    }

    /**
     * Метод для встановлення електронної пошти контрагента.
     * @param emailAddress нова електронна адреса контрагента
     */
    private void updateEmailAddress(String emailAddress) {
        if (!Validator.isValidEmailAddress(emailAddress)) {
            throw new IllegalArgumentException(
                    "Помилка: Електронна пошта не відповідає допустимому формату."
            );
        }

        this.emailAddress = emailAddress;
    }

    /**
     * Метод для зазначення повної адреси контрагента
     * @param city назва міста
     * @param region назва області
     * @param district назва району
     * @param postalCode поштовий індекс
     * @param streetAddress адреса контрагента
     */
    public void setFullAddress(
            String city,
            String region,
            String district,
            String postalCode,
            String streetAddress
    ) {
        Validator.validateString(city, "Місто");
        Validator.validateString(region, "Область");
        Validator.validateString(district, "Район");
        Validator.validateString(postalCode, "Поштовий індекс");

        this.city = city;
        this.region = region;
        this.district = district;
        this.postalCode = postalCode;

        updateAddress(streetAddress);
    }

    /**
     * Метод для зміни адреси контрагента
     * @param streetAddress адреса контрагента
     */
    public void updateAddress(String streetAddress) {
        Validator.validateString(streetAddress, "Адреса");
        this.streetAddress = streetAddress;
    }
}
