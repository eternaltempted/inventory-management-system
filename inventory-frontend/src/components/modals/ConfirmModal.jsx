export default function ConfirmModal({
  isOpen,
  title,
  confirmText = "Так",
  cancelText = "Ні",
  description,
  onConfirm,
  onCancel,
}) {
  if (!isOpen) return null;

  const handleSubmit = (e) => {
    e.preventDefault();
    onConfirm();
  };

  return (
    <dialog className="modal modal-open">
      <div className="modal-box rounded-xl">
        <div className="flex flex-col gap-2">
          <h3 className="font-bold text-lg">{title}</h3>
          <p className="text-gray-600 text-[15px]">{description}</p>
        </div>

        <form onSubmit={handleSubmit}>
          <div className="modal-action mt-4">
            <button type="submit" className="btn btn-primary">
              {confirmText}
            </button>

            <button
              type="button"
              className="btn btn-black"
              onClick={onCancel}
            >
              {cancelText}
            </button>
          </div>
        </form>
      </div>

      <div className="modal-backdrop" onClick={onCancel}></div>
    </dialog>
  );
}