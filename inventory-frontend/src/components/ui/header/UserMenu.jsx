import { useNavigate } from "react-router-dom";
import AuthService from "../../../services/core/AuthService";
import { IconServer2, IconSettings, IconUser } from "@tabler/icons-react";
import { useState } from "react";
import ConfirmModal from "../../modals/ConfirmModal";
import Notification from "../Notification";

/**
 * Частина навігації, відповідальна за навігацію до сторінки логіну при завершенні сеансу
 * @params onOpenSettings - визначає відображення налаштувань (за замовучванням - false)
 * @params setManagementModal - функція відображення модального вікна створення користувачів  системи (за замовучванням - false)
 * @params user - поточний користувач системи
 */
export default function UserMenu({onOpenSettings, user, setManagementModal}) {

    const [showModal, setShowModal] = useState(false);
    const [notification, setNotification] = useState(null);
    const navigate = useNavigate();
    
    const handleLogout = () => {
        AuthService.logout();
        setShowModal(false);

        setNotification({
            message: "Ви завершили сеанс",
            type: "success"
        });

        navigate("/login", {
            replace: true
        });
    }

    const handleOpenProfile =()=>{
        setNotification({
            message:"Ця функція на етапі розробки.",
            type: "info"
        })
    }

    return <>

        {notification && (
            <Notification message={notification.message}
                type={notification.type}
                onClose={() => setNotification(null)}
            />
        )}
        
        <ConfirmModal
            isOpen={showModal}
            title="Вихід із системи"
            description="Ви впевнені, що хочете завершити сеанс?"
            onCancel={() => setShowModal(false)}
            onConfirm={handleLogout}
        />

        <div className="navbar-end flex flex-row gap-2">

            {user?.role === "ADMINISTRATOR" && (
            <button
                type="button"
                className="btn btn-ghost btn-circle"
                onClick={() => {
                    setManagementModal(true);
                }}
                aria-label="Керування користувачами"
            >
                <IconServer2 stroke={2} />
            </button>
            )}

            <button
                type="button"
                className="btn btn-ghost btn-circle"
                onClick={onOpenSettings}
                aria-label="Налаштування"
            >
                <IconSettings stroke={2} />
            </button>

                <div className="dropdown dropdown-end">
                    <div tabIndex={0} role="button" className="cursor-pointer">
                        <IconUser stroke={2} />
                    </div>

                    <ul className="menu menu-sm dropdown-content bg-base-100 rounded-box z-10 mt-3 w-52 p-2 shadow-lg">
                        <li><button onClick={() => handleOpenProfile()}>Профіль</button></li>
                        <li><button onClick={() => setShowModal(true)}>Вихід</button></li>
                    </ul> 
                </div>
        </div>
    </>

}