
/**
 * Стандартне модальне вікно перегляду інформації
 * @param isOpen - перевіряється, чи відкрите модальне вікно
 * @param onClose - дія, що відбувається під час натиснення на кнопку закриття модального вікна
 * @param title - заголовок модального вікна
 * @param titleStyle - стилі заголовка модального вікна
 * @param children - дочірній елемент, яким можна керувати
 */
export default function Modal({isOpen, onClose, title, titleStyle, children}) {
    if (!isOpen) return null;

    return <>
    <dialog className="modal modal-open">
        <div className="modal-box rounded-xl">
            <h3 className={`font-bold text-lg ${titleStyle}`}>{title}</h3>

            <div className="py-4">
                {children}
            </div>

            <div className="modal-action">
                <button className="btn" onClick={onClose}>
                    Закрити
                </button>
            </div>
        </div>

        <div className="modal-backdrop" onClick={onClose}></div>

    </dialog>
    </>
}