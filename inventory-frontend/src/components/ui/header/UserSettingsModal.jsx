import { useEffect, useState } from "react";
import FormModal from "../../modals/FormModal";
import UserService from "../../../services/user/UserService";
import Notification from "../Notification";

/**
 * Модальне вікно користувача системи для налаштування загальної інформації про нього
 * @param isOpen - визначає, чи відкрите модальне вікно
 * @param onClose - обробник дії при закритті модального вікна налаштувань
 */
export default function UserSettingsModal({isOpen, onClose}) {
    const [formData, setFormData] = useState({
        firstName: "",
        surname: "",
        emailAddress: "",
        phoneNumber: ""
    });

    const [notification, setNotification] = useState(null);

    useEffect(() => {
        async function loadUser() {
            try {
                const user = await UserService.getCurrentUser();

                setFormData({
                    firstName: user.firstName ?? "",
                    surname: user.surname ?? "",
                    emailAddress: user.emailAddress ?? "",
                    phoneNumber: user.phoneNumber ?? "",
                    role: user.role ?? ""
                });
            } catch (error) {
                console.error(error);
            }
        }
        loadUser();
    }, []);

    return <>

        {notification && (
            <Notification 
                message={notification.message} 
                errors={notification.errors}
                type={notification.type} 
                onClose={() => setNotification(null)}/>
        )}

        <FormModal 
            isOpen={isOpen}
            size="md"
            onSubmit={async () => {
                try {
                    await UserService.editCurrentUser(formData);
                    setNotification({
                        type: "success",
                        message: "Дані успішно оновлено"
                    });

                    onClose();
                } catch (error) {
                    setNotification({
                        type: "error",
                        message: error.message,
                        errors: error.errors
                    });
                }
            }} 
            onClose={onClose}
            title="Налаштування користувача"
            description="Зміна даних користувача"
        >
            <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                <fieldset className="fieldset min-w-0">
                    <legend className="fieldset-legend">Ім'я</legend>
                    <input type="text" 
                    className="input w-full"
                    required
                    placeholder="Введіть ім'я"
                    value={formData.firstName}
                    onChange={(e) => setFormData(prev => ({
                        ...prev,
                        firstName: e.target.value
                    }))}
                    onKeyDown={(e) => {
                        if (e.key === " ") e.preventDefault();
                    }} maxLength={60} />
                </fieldset>

                <fieldset className="fieldset min-w-0">
                    <legend className="fieldset-legend">Прізвище</legend>
                    <input type="text" 
                    className="input w-full" 
                    required 
                    placeholder="Введіть прізвище" 
                    value={formData.surname}
                    onChange={(e) => setFormData(prev => ({
                        ...prev,
                        surname: e.target.value
                    }))}
                    onKeyDown={(e) => {
                        if (e.key === " ") e.preventDefault();
                    }} 
                    maxLength={60} />
                </fieldset>

                <fieldset className="fieldset min-w-0">
                    <legend className="fieldset-legend">Електронна пошта</legend>
                    <input type="email" 
                    className="input w-full" 
                    required
                    placeholder="Введіть пошту"
                    value={formData.emailAddress}
                    onChange={(e) => setFormData(prev => ({
                        ...prev,
                        emailAddress: e.target.value
                    }))}
                    onKeyDown={(e) => {
                        if (e.key === " ") e.preventDefault();
                    }} 
                    maxLength={254}
                    minLength={6}
                    title="Формат пошти: xxx@xxx.xxx" />
                </fieldset>

                <fieldset className="fieldset min-w-0">
                    <legend className="fieldset-legend">Номер телефону</legend>
                    <input type="tel" 
                    className="input w-full" 
                    required  
                    placeholder="Введіть номер телефону"
                    onChange={(e) => setFormData(prev => ({
                        ...prev,
                        phoneNumber: e.target.value
                    }))}
                    value={formData.phoneNumber}
                    onKeyDown={(e) => {
                        if (e.key === " ") e.preventDefault();
                        
                    }}
                    minLength={13}
                    maxLength={13}
                    pattern="^\+380[0-9]{9}$"
                    title="Формат номера: +380ХХХХХХХХХ" />
                </fieldset>
            </div>
        </FormModal>
    </>
}