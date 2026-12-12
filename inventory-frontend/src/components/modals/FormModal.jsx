export default function FormModal({
    isOpen,
    isSubmitDisabled = false,
    showSubmit = true,
    submitText = "Зберегти",
    title,
    description,
    onSubmit,
    onClose = () => {},
    children
}) {
    if (!isOpen) return null;

    const handleSubmit = (e) => {
        e.preventDefault();
        onSubmit?.();
    };

    return (
        <dialog className="modal modal-open">
            <div className="modal-box w-8/12 max-w-3xl rounded-xl p-5">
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