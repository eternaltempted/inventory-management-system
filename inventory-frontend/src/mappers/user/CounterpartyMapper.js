
/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
class CounterpartyMapper {
  static toTableRows(counterparties) {
    return counterparties.map((counterparty) => [
      counterparty.id,
      counterparty.firstName,
      counterparty.surname,
      counterparty.companyName,
      counterparty.emailAddress,
      counterparty.phoneNumber,
      counterparty.city,
      counterparty.region,
      counterparty.district,
      counterparty.postalCode,
      counterparty.streetAddress,
    ]);
  }

  static toFormData(data = {}) {
    return {
      firstName: data.firstName?.trim() || null,
      surname: data.surname?.trim() || null,
      companyName: data.companyName?.trim() || null,
      emailAddress: data.emailAddress ?? "",
      phoneNumber: data.phoneNumber ?? "",
      city: data.city ?? "",
      region: data.region ?? "",
      district: data.district ?? "",
      postalCode: data.postalCode ?? "",
      streetAddress: data.streetAddress ?? "",
    };
  }

  static toCreateRequest(data) {
    return this.toFormData(data);
  }

  static toEditRequest(data) {
    return this.toCreateRequest(data);
  }

  static toViewRequest(data) {
    return {
      id: data.id,
      firstName: data.firstName,
      surname: data.surname,
      companyName: data.companyName,
      emailAddress: data.emailAddress,
      phoneNumber: data.phoneNumber,
      city: data.city,
      region: data.region,
      district: data.district,
      streetAddress: data.streetAddress,
    };
  }
}

export default CounterpartyMapper;
