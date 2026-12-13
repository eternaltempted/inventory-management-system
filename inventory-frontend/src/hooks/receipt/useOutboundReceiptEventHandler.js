import OutboundReceiptMapper from "../../mappers/receipt/OutboundReceiptMapper";
import OutboundReceiptService from "../../services/receipt/OutboundReceiptService";

export default function useOutboundReceiptEventHandler({
  inboundReceiptData,
  setInboundReceiptData,
  setRows,
  setNotification,
  modalState,
  setModalState,
  itemData,
  setItemData,
  setReceiptItems,
}) {
  const refreshReceipts = async () => {
    const receipts = await OutboundReceiptService.getReceipts();
    const sorted = [...receipts].sort((a, b) => b.id - a.id);

    setRows(OutboundReceiptMapper.toTableRows(sorted));
  };

  const resetModal = () => {
    setModalState({
      mode: null,
      selectedId: null,
      initialData: null,
      showConfirm: false,
    });
  };

  const handleOpenCreateModal = () => {
    const emptyData = OutboundReceiptMapper.toFormData();

    setInboundReceiptData(emptyData);
    setModalState({
      mode: "register",
      selectedId: null,
      initialData: emptyData,
      showConfirm: false,
    });
  };

  const handleOpenViewModal = async (receiptId) => {
    try {
      const receipt = await OutboundReceiptService.getReceipt(receiptId);
      const mappedData = OutboundReceiptMapper.toViewData(receipt);

      setInboundReceiptData(mappedData);

      setModalState({
        mode: "view",
        selectedId: receiptId,
        initialData: mappedData,
        showConfirm: false,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleSaveNewReceipt = async () => {
    try {
      const request = OutboundReceiptMapper.toCreateRequest(inboundReceiptData);
      await OutboundReceiptService.createReceipt(request);

      await refreshReceipts();

      setInboundReceiptData(OutboundReceiptMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Чернетку видаткової накладної "${inboundReceiptData.title}" створено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenEditModal = async (receiptId) => {
    try {
      const receipt = await OutboundReceiptService.getReceipt(receiptId);
      const mappedData = OutboundReceiptMapper.toFormData(receipt);

      const formData = {
        ...mappedData,
        counterpartyId: String(mappedData.counterpartyId ?? ""),
      };

      setInboundReceiptData(formData);
      setModalState({
        mode: "edit",
        selectedId: receiptId,
        initialData: formData,
        showConfirm: false,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleSaveReceiptChanges = async (
    receiptId = modalState.selectedId,
  ) => {
    try {
      const request = OutboundReceiptMapper.toEditRequest(inboundReceiptData);

      await OutboundReceiptService.editReceipt(receiptId, request);
      await refreshReceipts();

      setInboundReceiptData(OutboundReceiptMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Видаткову накладну №${receiptId} збережено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handlePostReceipt = async (receiptId) => {
    try {
      await OutboundReceiptService.postReceipt(receiptId);
      await refreshReceipts();

      resetModal();

      setNotification({
        type: "success",
        message: "Видаткову накладну успішно проведено.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenDeleteModal = async (receiptId) => {
    try {
      const receipt = await OutboundReceiptService.getReceipt(receiptId);

      if (!receipt) {
        setNotification({
          type: "error",
          message: "Видаткової накладної не існує в системі.",
        });
        return;
      }

      setModalState({
        mode: "delete",
        selectedId: receiptId,
        initialData: null,
        showConfirm: false,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleDeleteReceipt = async (receiptId = modalState.selectedId) => {
    try {
      await OutboundReceiptService.deleteReceipt(receiptId);
      await refreshReceipts();

      resetModal();

      setNotification({
        type: "success",
        message: `Видаткову накладну №${receiptId} видалено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenItemsModal = async (receiptId) => {
    try {
      const items = await OutboundReceiptService.getItems(receiptId);

      setReceiptItems(items);
      setItemData(OutboundReceiptMapper.toFormData());

      setModalState({
        mode: "items",
        selectedId: receiptId,
        initialData: null,
        showConfirm: false,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

    const handleOpenCourierModal = async (receiptId) => {
        try {
            const receipt = await OutboundReceiptService.getReceipt(receiptId);

            if (!receipt) {
                setNotification({
                type: "error",
                message: "Видаткової накладної не існує в системі.",
                });
                return;
            }

        setItemData(OutboundReceiptMapper.toAssignCourierData());

        setModalState({
            mode: "courier",
            selectedId: receiptId,
            initialData: null,
            showConfirm: false,
        });
        } catch (error) {
        setNotification({
            type: "error",
            message: error.message,
            errors: error.errors,
        });
        }
    };

    const handleAssignCourier = async () => {
        // todo: todo....... todo...............
    }

  const handleAddItem = async () => {
    try {
      const request = OutboundReceiptMapper.toCreateRequest(itemData);
      await OutboundReceiptService.addItem(modalState.selectedId, request);
      const items = await OutboundReceiptService.getItems(
        modalState.selectedId,
      );

      setReceiptItems(items);
      setItemData(OutboundReceiptMapper.toFormData());

      setNotification({
        type: "success",
        message: "Товар успішно додано до накладної.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  return {
    handleOpenCreateModal,
    handleSaveNewReceipt,
    handleOpenEditModal,
    handleSaveReceiptChanges,
    handlePostReceipt,
    handleOpenDeleteModal,
    handleDeleteReceipt,
    handleOpenViewModal,
    handleAddItem,
    handleOpenCourierModal,
    handleOpenItemsModal,
  };
}
