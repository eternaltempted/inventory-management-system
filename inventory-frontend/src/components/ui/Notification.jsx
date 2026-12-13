import { useEffect } from "react";
import {
    IconCheck,
    IconAlertCircle,
    IconAlertTriangle,
    IconInfoCircle,
    IconX
} from "@tabler/icons-react";

/**
 * Стилі сповіщень з іконками, кольорами, фоном та заголовком
 */
const styles = {
    success: {
        icon: IconCheck,
        color: "text-success",
        bg: "bg-success/20",
        title: "Успішно"
    },
    error: {
        icon: IconAlertCircle,
        color: "text-error",
        bg: "bg-error/20",
        title: "Помилка"
    },
    warning: {
        icon: IconAlertTriangle,
        color: "text-warning",
        bg: "bg-warning/20",
        title: "Увага"
    },
    info: {
        icon: IconInfoCircle,
        color: "text-info",
        bg: "bg-info/20",
        title: "Інформація"
    }
};

/**
 * Компонент сповіщення 
 * @param errors - список помилок у разі їх перехоплення через try/catch
 * @param message - повідомлення сповіщення
 * @param type - тип сповіщення (за замовчуванням - success)
 * @param onClose - дія, що відбувається після закінчення таймера або при закритті сповіщення вручну
 */
export default function Notification({ errors, message, type = "success", onClose }) {
    useEffect(() => {
        const timer = setTimeout(onClose, 5000);
        return () => clearTimeout(timer);
    }, [onClose]);

    const style = styles[type] ?? styles.info;
    const Icon = style.icon;

    return (
        <div className="fixed top-6 right-6 z-9999 flex items-center gap-3 min-w-72 max-w-sm p-4 bg-base-100 border border-base-300/50 rounded-2xl shadow-lg">

            <div className={`flex items-center justify-center size-10 shrink-0 rounded-xl ${style.bg}`}>
                <Icon size={22} stroke={1.8} className={style.color} />
            </div>

            <div className="flex flex-col gap-1 flex-1 min-w-0">
                <span className="text-sm font-semibold text-base-content">
                    {style.title}
                </span>

                {message && (
                    <span className="text-sm text-base-content/70 wrap-break-word whitespace-normal">
                        {message}
                    </span>
                )}

                {errors && Object.entries(errors).map(([field, message]) => (
                    <span key={field} className="text-sm text-base-content/70 wrap-break-word whitespace-normal">
                        {message}
                    </span>
                ))}
            </div>

            <button
                type="button"
                onClick={onClose}
                className="btn btn-ghost btn-xs btn-circle text-base-content/50"
                aria-label="Закрити"
            >
                <IconX size={16} />
            </button>
        </div>
    );
}