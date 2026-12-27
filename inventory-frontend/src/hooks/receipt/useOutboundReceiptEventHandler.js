import OutboundReceiptItemMapper from "../../mappers/receipt/OutboundReceiptItemMapper";
import OutboundReceiptMapper from "../../mappers/receipt/OutboundReceiptMapper";
import OutboundReceiptService from "../../services/receipt/OutboundReceiptService";

/**
 * Хук для керування подіями обліку видаткових накладних
 * @param outboundReceiptData - дані видаткових накладних
 * @param setOutboundReceiptData - функція оновлення даних видаткових накладних
 * @param tableState - стан таблиці сторінки обліку видаткових накладних
 * @param setTableState - функція оновлення рядків таблиці сторінки обліку видаткових накладних
 * @param setNotification - функція створення сповіщення про виконання операцій
 * @param modalState - дані модального вікна
 * @param setModalState - функція оновлення даних модального вікна
 * @param itemData - дані про конкретну позицію
 * @param setItemData - функція оновлення даних товарної позиції, що додається до видаткової накладної
 * @param setReceiptItems - функція оновлення товарних позицій накладної у разі додавання товара до накладної
 * @returns функції для створення, редагування, перегляду, проведення, призначення водія та видалення видаткових накладних
 */
export default function useOutboundReceiptEventHandler({
  outboundReceiptData,
  setOutboundReceiptData,
  tableState,
  setTableState,
  setNotification,
  modalState,
  setModalState,
  itemData,
  setItemData,
  setReceiptItems,
}) {
  const refreshReceipts = async () => {
    const request = await OutboundReceiptService.getReceipts(
      tableState.currentPage,
      tableState.itemsPerPage,
      tableState.search
    );

    setTableState((prev) => ({
      ...prev,
      rows: OutboundReceiptMapper.toTableRows(request.content),
      totalPages: request.page.totalPages,
      totalElements: request.page.totalElements
    }))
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

    setOutboundReceiptData(emptyData);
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

      setOutboundReceiptData(mappedData);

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
      const request =
        OutboundReceiptMapper.toCreateRequest(outboundReceiptData);
      await OutboundReceiptService.createReceipt(request);

      await refreshReceipts();

      setOutboundReceiptData(OutboundReceiptMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Чернетку видаткової накладної "${outboundReceiptData.title}" створено.`,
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

      setOutboundReceiptData(formData);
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
      const request = OutboundReceiptMapper.toEditRequest(outboundReceiptData);

      await OutboundReceiptService.editReceipt(receiptId, request);
      await refreshReceipts();

      setOutboundReceiptData(OutboundReceiptMapper.toFormData());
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
      setItemData(OutboundReceiptItemMapper.toFormData());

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
        mode: "assign",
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

  const handleAssignCourier = async (receiptId, courierId) => {
    try {
      await OutboundReceiptService.assignCourier(receiptId, courierId);
      await refreshReceipts();

      resetModal();

      setNotification({
        type: "success",
        message: "Кур'єра було призначено на видаткову накладну.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleAddItem = async () => {
    try {
      const request = OutboundReceiptItemMapper.toCreateRequest(
        itemData,
        modalState.selectedId,
      );
      await OutboundReceiptService.addItem(modalState.selectedId, request);
      const items = await OutboundReceiptService.getItems(
        modalState.selectedId,
      );

      setReceiptItems(items);
      setItemData(OutboundReceiptItemMapper.toFormData());
      refreshReceipts();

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
    handleAssignCourier,
    handleOpenItemsModal,
  };
}
