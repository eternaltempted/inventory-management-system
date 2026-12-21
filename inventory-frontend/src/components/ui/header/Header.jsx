import { IconPackages} from "@tabler/icons-react";
import { Link } from "react-router-dom";
import UserMenu from "./UserMenu";
import { useEffect, useState } from "react";
import UserSettingsModal from "./UserSettingsModal";
import UserManagementModal from "./UserManagementModal";
import Notification from "../Notification";
import UserService from "../../../services/user/UserService";

/**
 * Хедер з навігацією та кнопками для керування користувацькими налаштуваннями
 */
export default function Header() {

    const [showSettings, setShowSettings] = useState(false);
    const [managementModal, setManagementModal] = useState(false);
    const [notification, setNotification] = useState(null);

    const [user, setUser] = useState(null);

    useEffect(() => {
        const loadCurrentUser = async () => {
            try {
                const data = await UserService.getCurrentUser();
                setUser(data);
            } catch (error) {
                setNotification({
                    type: "error",
                    message: "Не вдалося завантажити користувача."
                })
            }
        };
        loadCurrentUser();
    }, []);

    return <>

        {notification && (
            <Notification
                type={notification.type}
                message={notification.message}
                errors={notification.errors}
                onClose={() => setNotification(null)}
            />
        )}       

        <UserSettingsModal
                isOpen={showSettings}
                onClose={() => setShowSettings(false)}
            />

        <UserManagementModal
            setNotification={setNotification}
            isOpen={managementModal}
            onClose={() => setManagementModal(false)}/>

        <div className="navbar bg-base-100 shadow-sm px-6">

            <div className="navbar-start">
                <Link to="/" className="text-xl font-bold">
                    <div className="flex flex-row gap-2 items-center">
                        <IconPackages stroke={1.5}/>
                        <span>IMS</span>
                    </div>
                </Link>

                <div className="dropdown lg:hidden ml-2">
                    <div tabIndex={0} role="button" className="btn btn-ghost">
                        ☰
                    </div>

                    <ul className="menu menu-sm dropdown-content bg-base-100 rounded-box z-10 mt-3 w-52 p-2 shadow">
                        <li><Link to="/">Дашборд</Link></li>
                        <li><Link to="/inventory">Інвентар</Link></li>
                        <li><Link to="/inbound-receipts">Надходження</Link></li>
                        <li><Link to="/outbound-receipts">Відвантаження</Link></li>
                        <li>
                            <a>Товари</a>
                            <ul className="p-2">
                                <li><Link to="/products">Товарні позиції</Link></li>
                                <li><Link to="/categories">Категорії товарів</Link></li>
                                <li><Link to="/measures">Одиниці виміру</Link></li>
                            </ul>
                        </li>
                        <li><Link to="/counterparties">Контрагенти</Link></li>
                    </ul>
                </div>
            </div>

            <div className="navbar-center hidden lg:flex">
                <ul className="menu menu-horizontal px-1">
                    <li><Link to="/">Дашборд</Link></li>
                    <li><Link to="/inventory">Інвентар</Link></li>
                    <li><Link to="/inbound-receipts">Надходження</Link></li>
                    <li><Link to="/outbound-receipts">Відвантаження</Link></li>
                    <li>
                        <details>
                            <summary>Товари</summary>
                            <ul className="p-2 bg-base-100 w-40 z-1">
                                <li><Link to="/products">Товарні позиції</Link></li>
                                <li><Link to="/categories">Категорії товарів</Link></li>
                                <li><Link to="/measures">Одиниці виміру</Link></li>
                            </ul>
                        </details>
                    </li>
                    <li><Link to="/counterparties">Контрагенти</Link></li>
                </ul>
            </div>
            
            <UserMenu 
            onOpenSettings={() => setShowSettings(true)}
            user={user}
            setManagementModal={setManagementModal}/>
        </div>
    </>
}