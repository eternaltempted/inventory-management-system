/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
export default class UserMapper {

  static toTableRows(users) {
    return users.map((user) => [
        user.id,
        user.firstName,
        user.surname,
        user.emailAddress,
        user.phoneNumber,
        user.role,
        user.active
    ])
  }

  static toFormData(data = {}) {
    return {
      firstName: data.firstName?.trim() || null,
      surname: data.surname?.trim() || null,
      emailAddress: data.emailAddress ?? "",
      phoneNumber: data.phoneNumber ?? "",
      role: data.role ?? "",
    };
  }

  static toCreateRequest(data) {
    return {
        actor: {
            ...this.toFormData(data)
        },
        pwd: data.pwd
    }
  }

  static toEditRequest(data) {
    return {
        id: data.id,
        firstName: data.firstName,
        surname: data.surname,
        emailAddress: data.emailAddress,
        phoneNumber: data.phoneNumber,
        role: data.role,
    }
  }

  static toViewData(data) {
    return {
        id: data.id,
        firstName: data.firstName,
        surname: data.surname,
        emailAddress: data.emailAddress,
        phoneNumber: data.phoneNumber,
        role: data.role,
        active: data.active
    }
  }
}
