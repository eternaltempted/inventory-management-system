export default function ConfirmModal({isOpen, title, description, onSubmit, onClose}) {
    if (!isOpen) return null;

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit();
    }

    return <>
    <dialog className="modal modal-open">
        <div className="modal-box rounded-xl">
            <div className="flex flex-col gap-2">
                <h3 className={`font-bold text-lg`}>{title}</h3>
                <p className="text-gray-600 text-[15px]">{description}</p>
            </div>

            <form onSubmit={handleSubmit}>
                <div className="modal-action mt-4">
                    <button type="submit" className="btn btn-primary" onClick={onSubmit}>
                        Так
                    </button>
                    <button type="button" className="btn btn-black" onClick={onClose}>
                        Ні
                    </button>
                </div>
            </form>
        </div>

        <div className="modal-backdrop" onClick={onClose}></div>

    </dialog>
    </>
}