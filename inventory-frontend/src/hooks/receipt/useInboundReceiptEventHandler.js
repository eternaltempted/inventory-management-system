import InboundReceiptItemMapper from "../../mappers/receipt/InboundReceiptItemMapper";
import InboundReceiptMapper from "../../mappers/receipt/InboundReceiptMapper";
import InboundReceiptService from "../../services/receipt/InboundReceiptService";

/**
 * Хук для керування подіями обліку прибуткових накладних
 * @param inboundReceiptData - дані прибуткових накладних
 * @param setInboundReceiptData - функція оновлення даних прибуткових накладних
 * @param tableState - стан таблиці сторінки обліку прибуткових накладних
 * @param setTableState - функція оновлення таблиці сторінки обліку прибуткових накладних
 * @param setNotification - функція створення сповіщення про виконання операцій
 * @param modalState - дані модального вікна
 * @param setModalState - функція оновлення даних модального вікна
 * @param itemData - дані про конкретну позицію
 * @param setItemData - функція оновлення даних товарної позиції, що додається до прибуткової накладної
 * @param setReceiptItems - функція оновлення товарних позицій накладної у разі додавання товара до накладної
 * @returns функції для створення, редагування, перегляду, проведення та видалення прибуткових накладних
 */
export default function useInboundReceiptEventHandler({
  inboundReceiptData,
  setInboundReceiptData,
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
    const request = await InboundReceiptService.getReceipts(
      tableState.currentPage,
      tableState.itemsPerPage,
      tableState.search
    );

    setTableState((prev) => ({
      ...prev,
      rows: InboundReceiptMapper.toTableRows(request.content),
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
    const emptyData = InboundReceiptMapper.toFormData();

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
      const receipt = await InboundReceiptService.getReceipt(receiptId);
      const mappedData = InboundReceiptMapper.toViewData(receipt);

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
      const request = InboundReceiptMapper.toCreateRequest(inboundReceiptData);
      await InboundReceiptService.createReceipt(request);

      await refreshReceipts();

      setInboundReceiptData(InboundReceiptMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Чернетку прибуткової накладної "${inboundReceiptData.title}" створено.`,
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
      const receipt = await InboundReceiptService.getReceipt(receiptId);
      const mappedData = InboundReceiptMapper.toFormData(receipt);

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
      const request = InboundReceiptMapper.toEditRequest(inboundReceiptData);

      await InboundReceiptService.editReceipt(receiptId, request);
      await refreshReceipts();

      setInboundReceiptData(InboundReceiptMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Прибуткову накладну №${receiptId} збережено.`,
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
      await InboundReceiptService.postReceipt(receiptId);
      await refreshReceipts();

      resetModal();

      setNotification({
        type: "success",
        message: "Прибуткову накладну успішно проведено.",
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
      const receipt = await InboundReceiptService.getReceipt(receiptId);

      if (!receipt) {
        setNotification({
          type: "error",
          message: "Прибуткової накладної не існує в системі.",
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
      await InboundReceiptService.deleteReceipt(receiptId);
      await refreshReceipts();

      resetModal();

      setNotification({
        type: "success",
        message: `Прибуткову накладну №${receiptId} видалено.`,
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
      const items = await InboundReceiptService.getItems(receiptId);

      setReceiptItems(items);
      setItemData(InboundReceiptItemMapper.toFormData());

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

  const handleAddItem = async () => {
    try {
      const request = InboundReceiptItemMapper.toCreateRequest(itemData);
      await InboundReceiptService.addItem(modalState.selectedId, request);
      const items = await InboundReceiptService.getItems(modalState.selectedId);

      setReceiptItems(items);
      setItemData(InboundReceiptItemMapper.toFormData());

      setNotification({
        type: "success",
        message: "Товар успішно додано до накладної.",
      });

      refreshReceipts();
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
    handleOpenItemsModal,
  };
}
