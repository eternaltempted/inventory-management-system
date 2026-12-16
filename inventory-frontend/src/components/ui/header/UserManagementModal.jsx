import { useState } from "react";
import FormModal from "../../modals/FormModal";
import UserMapper from "../../../mappers/user/UserMapper";
import UserService from "../../../services/user/UserService";

/**
 * Модальне вікно керування користувачами системи
 * @param setNotification - функція оновлення сповіщення
 * @param isOpen - визначає, чи відкрите модальне вікно
 * @param onClose - обробник дії при закритті модального вікна налаштувань
 */
export default function UserManagementModal({ 
    setNotification,
    isOpen,
    onClose
}) {

  const [userData, setUserData] = useState(UserMapper.toFormData());

  const roles = ["ADMINISTRATOR", "MANAGER", "COURIER", "WAREHOUSE_KEEPER"];
  const handleRegistration = async () => {
    try {
      const request = UserMapper.toCreateRequest(userData);
      const user = await UserService.registerUser(request);

      setNotification({
        type: "success",
        message: `Користувача ${user.emailAddress} було зареєстровано в системі IMS.`,
      });

      setUserData(UserMapper.toFormData());
      onClose();
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const updateField = (field, value) => {
    setUserData((data) => ({
      ...data,
      [field]: value,
    }));
  };

const isFormValid = () => {
  return Boolean(
    userData.firstName.trim() &&
    userData.surname.trim() &&
    userData.emailAddress.trim() &&
    userData.phoneNumber.trim() &&
    userData.role &&
    userData.pwd.trim()
  );
};

  return (
    <>
      <FormModal
        isOpen={isOpen}
        size='md'
        isSubmitDisabled={() => {
            !isFormValid()
        }}
        showSubmit={true}
        submitText='Зареєструвати користувача'
        title={"Створення користувача системи"}
        description={"Внесіть дані про нового користувача системи"}
        onSubmit={handleRegistration}
        onClose={onClose}
      >
        <div className='flex flex-col gap-6'>
          <section>
            <h2 className='font-semibold mb-3'>
              Інформація про нового користувача
            </h2>

            <div className='grid grid-cols-2 gap-4'>
              <fieldset className='fieldset'>
                <legend className='fieldset-legend'>Ім'я</legend>
                <input
                  className='input input-bordered w-full'
                  value={userData.firstName}
                  placeholder="Ім'я"
                  onChange={(e) => updateField("firstName", e.target.value)}
                  pattern="[A-Za-zА-Яа-яІіЇїЄҐґ']+"
                  maxLength={60}
                />
              </fieldset>

              <fieldset className='fieldset'>
                <legend className='fieldset-legend'>Прізвище</legend>
                <input
                  className='input input-bordered w-full'
                  value={userData.surname}
                  placeholder='Прізвище'
                  onChange={(e) => updateField("surname", e.target.value)}
                  pattern="[A-Za-zА-Яа-яІіЇїЄҐґ']+"
                  maxLength={60}
                />
              </fieldset>

              <fieldset className='fieldset'>
                <legend className='fieldset-legend'>Номер телефону</legend>
                <input
                  required
                  type='tel'
                  className='input input-bordered w-full'
                  value={userData.phoneNumber}
                  placeholder='+380...'
                  onChange={(e) => updateField("phoneNumber", e.target.value)}
                  maxLength={13}
                />
                <p className='label'>Дозволяється формат +380ХХХХХХХХХ</p>
              </fieldset>

              <fieldset className='fieldset'>
                <legend className='fieldset-legend'>Електронна пошта</legend>
                <input
                  type='email'
                  required
                  className='input input-bordered w-full'
                  value={userData.emailAddress}
                  placeholder='example@email.com'
                  onChange={(e) => updateField("emailAddress", e.target.value)}
                  maxLength={60}
                />
              </fieldset>

              <fieldset className='fieldset'>
                <legend className='fieldset-legend'>Роль користувача</legend>

                <select
                  className='select select-bordered w-full'
                  value={userData.role}
                  onChange={(e) => updateField("role", e.target.value)}
                >
                  <option value='' disabled>
                    Роль
                  </option>

                  {roles.map((role) => (
                    <option key={role} value={role}>
                      {role}
                    </option>
                  ))}
                </select>

                <p className='label'>Виберіть роль зі списку</p>
              </fieldset>

              <fieldset className='fieldset'>
                <legend className='fieldset-legend'>Пароль користувача</legend>
                <input
                  type='password'
                  required
                  className='input input-bordered w-full'
                  value={userData.pwd}
                  placeholder='Пароль'
                  onChange={(e) => updateField("pwd", e.target.value)}
                  maxLength={60}
                />
              </fieldset>
            </div>
          </section>
        </div>
      </FormModal>
    </>
  );
}
