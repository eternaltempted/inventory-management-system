export default function FormModal({isOpen, title, description, onSubmit, onClose, children}) {
    if (!isOpen) return null;

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit();
    }

    return <>
    <dialog className="modal modal-open">
        <div className="modal-box rounded-xl">
            <div className="flex flex-col gap-.8">
                <h3 className={`font-bold text-lg >`}>{title}</h3>
                <p className="text-gray-400 text-sm">{description}</p>
            </div>

            <form onSubmit={handleSubmit}>
                <div className="py-4">
                    {children}
                </div>

                <div className="modal-action">
                    <button type="submit" className="btn btn-primary" onClick={onSubmit}>
                        Зберегти
                    </button>
                    <button type="button" className="btn btn-black" onClick={onClose}>
                        Скасувати зміни
                    </button>
                </div>
            </form>
        </div>

        <div className="modal-backdrop" onClick={onClose}></div>

    </dialog>
    </>
}