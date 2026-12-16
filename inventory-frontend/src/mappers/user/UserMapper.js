/**
 * Клас для перетворення отриманих даних з серверної частини в різні формати
 */
class UserMapper {
  static toTableRows(users) {
    return users.map((user) => [
      user.id,
      user.firstName,
      user.surname,
      user.emailAddress,
      user.phoneNumber,
      user.role,
      user.active,
    ]);
  }

  static toFormData(data = {}) {
    return {
      firstName: data.firstName?.trim() || null,
      surname: data.surname?.trim() || null,
      emailAddress: data.emailAddress ?? "",
      phoneNumber: data.phoneNumber ?? "",
      role: data.role ?? "",
      pwd: data.pwd ?? "",
    };
  }

  static toCreateRequest(data) {
    return {
      actor: {
        firstName: data.firstName?.trim() || null,
        surname: data.surname?.trim() || null,
        emailAddress: data.emailAddress,
        phoneNumber: data.phoneNumber,
        role: data.role,
      },
      pwd: data.pwd,
    };
  }

  static toEditRequest(data) {
    return {
      id: data.id,
      firstName: data.firstName,
      surname: data.surname,
      emailAddress: data.emailAddress,
      phoneNumber: data.phoneNumber,
      role: data.role,
    };
  }

  static toViewData(data) {
    return {
      id: data.id,
      firstName: data.firstName,
      surname: data.surname,
      emailAddress: data.emailAddress,
      phoneNumber: data.phoneNumber,
      role: data.role,
      active: data.active,
    };
  }
}

export default UserMapper;
