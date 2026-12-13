
/**
 * Стандартне модальне вікно з формою для заповнення інформації
 * @param isOpen - перевіряється, чи наявне модальне вікно
 * @param size - розмір модального вікна (за замовчуванням - lg)
 * @param isSubmitDisabled - визначає, чи має бути вимкнена кнопка підтвердження (за замовчуванням - false)
 * @param showSubmit - визначає, чи відображається кнопка підтвердження (за замовчуванням - true)
 * @param submitText - текст кнопки підтвердження (за замовчуванням - зберегти)
 * @param title - заголовок модального вікна
 * @param description - опис модального вікна
 * @param onSubmit - обробляє дію при натисненні на кнопку підтвердження
 * @param onClose - обробляє дію при натисненні на кнопку закриття модального вікна
 * @param children - дочірній елемент, яким можна керувати
 */
export default function FormModal({
    isOpen,
    size = "lg",
    isSubmitDisabled = false,
    showSubmit = true,
    submitText = "Зберегти",
    title,
    description,
    onSubmit,
    onClose = () => {},
    children
}) {

    const modalSizes = {
        sm: "max-w-md",
        md: "max-w-xl",
        lg: "max-w-2xl",
        xl: "max-w-4xl",
        full: "max-w-5xl"
    }
    
    if (!isOpen) return null;

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit?.();
    };

    return (
        <dialog className="modal modal-open">
            <div className={`modal-box w-11/12 ${modalSizes[size] ?? modalSizes.lg}  rounded-xl p-5`}>
                <div className="flex flex-col gap-1">
                    <h3 className="font-bold text-lg">{title}</h3>
                    <p className="text-gray-400 text-sm">{description}</p>
                </div>

                <form onSubmit={handleSubmit}>
                    <div className="py-4">
                        {children}
                    </div>

                    <div className="modal-action">
                        {showSubmit && (
                            <button
                                type="submit"
                                className="btn btn-primary"
                                disabled={isSubmitDisabled}
                            >
                                {submitText}
                            </button>
                        )}

                        <button
                            type="button"
                            className="btn"
                            onClick={onClose}
                        >
                            {showSubmit ? "Скасувати" : "Закрити"}
                        </button>
                    </div>
                </form>
            </div>

            <div
                className="modal-backdrop"
                onClick={onClose}
            />
        </dialog>
    );
}