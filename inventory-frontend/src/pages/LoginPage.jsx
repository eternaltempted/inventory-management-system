import { useState } from "react";
import AuthService from "../services/core/AuthService";
import DeveloperCard from "../components/ui/cards/DeveloperCard";
import { useNavigate } from "react-router-dom";
import Notification from "../components/ui/Notification";
import UserService from "../services/user/UserService";

/**
 * Сторінка входу у вебзастосунок
 */
export default function LoginPage() {
    const [email, setEmail] = useState("");
    const [password, setPassword] = useState("");
    const [notification, setNotification] = useState(null);
    const [showModal, setShowModal] = useState(false);

    const navigate = useNavigate();

    async function handleLogin(e) {
        e.preventDefault();

        try {
            await AuthService.login(email, password);
            console.log(UserService.getCurrentUser());
            navigate("/");
        } catch (err) {
            setNotification({
                message: err.message,
                type: "error"
            });
        }
    }

    return <>
        {notification && (
            <Notification 
                message={notification.message} 
                type={notification.type} 
                onClose={() => setNotification(null)}/>
        )}

        <section className="bg-primary">
            <div className="flex flex-col items-center justify-center min-h-screen">
                <form onSubmit={handleLogin} className="fieldset flex flex-col shadow-xl bg-white border-base-200 rounded-xl w-xs border-3 p-8">
                    <div className="py-2">
                        <fieldset>
                            <legend className="font-bold text-lg text-primary">Вхід до IMS</legend>
                        </fieldset>
                        <p className="text-gray-500">Система управління складськими залишками</p>
                    </div>

                    <label className="label">Електронна пошта</label>
                    <input type="email" 
                            className="input" 
                            placeholder="Введіть електронну пошту"
                            value={email}
                            required
                            onChange={(e) => setEmail(e.target.value)}
                    />

                    <label className="label">Пароль</label>
                    <input type="password" 
                            className="input" 
                            placeholder="Введіть ваш пароль" 
                            value={password} 
                            required
                            onChange={(e) => setPassword(e.target.value)} 
                    />

                    <button type="submit" className="btn btn-primary mt-4">Увійти</button>
                </form>
                <div className="p-4">
                    <a onClick={() => setShowModal(true)} className="cursor-pointer">
                        <p className="text-sm text-white">Про продукт</p>
                    </a>
                    <DeveloperCard isOpen={showModal} onClose={() => setShowModal(false)}/>
                </div>
            </div>
        </section>
    </>
}