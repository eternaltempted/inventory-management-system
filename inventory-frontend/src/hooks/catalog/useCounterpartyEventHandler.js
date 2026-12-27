import CounterpartyMapper from "../../mappers/user/CounterpartyMapper";
import CounterpartyService from "../../services/user/CounterpartyService";

/**
 * Хук для керування подіями контрагентів.
 * @param counterpartyData - дані контрагента
 * @param tableState - стан таблиці контрагентів
 * @param setCounterpartyData - функція оновлення даних контрагента
 * @param setTableState - функція оновлення даних таблиці контрагентів
 * @param setNotification - функція створення сповіщення про виконання операцій
 * @param modalState - дані модального вікна
 * @param setModalState - функція оновлення даних модального вікна
 * @returns функції для створення, редагування, перегляду та видалення контрагентів
 */
export default function useCounterpartyEventHandler({
  counterpartyData,
  tableState,
  setCounterpartyData,
  setTableState,
  setNotification,
  modalState,
  setModalState,
}) {
  const refreshCounterparties = async () => {
    const request = await CounterpartyService.getAll(
      tableState.currentPage, tableState.itemsPerPage, tableState.search
    );

    setTableState((prev) => ({
      ...prev,
      rows: CounterpartyMapper.toTableRows(request.content),
      totalPages: request.page.totalPages,
      totalElements: request.page.totalElements,
    }));
  };

  const evictModalState = () => {
    setModalState({
      mode: null,
      selectedId: null,
      initialData: null,
      showConfirm: false,
    });
  };

  const handleOpenCreateModal = () => {
    const emptyData = CounterpartyMapper.toFormData();

    setCounterpartyData(emptyData);

    setModalState((prev) => ({
      ...prev,
      mode: "create",
      selectedId: null,
      initialData: emptyData,
      showConfirm: false,
    }));
  };

  const handleCreateCounterparty = async () => {
    try {
      const request = CounterpartyMapper.toCreateRequest(counterpartyData);

      await CounterpartyService.createCounterparty(request);
      await refreshCounterparties();

      setCounterpartyData(CounterpartyMapper.toFormData());
      evictModalState();

      setNotification({
        type: "success",
        message: "Контрагента успішно створено.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenEditModal = async (counterpartyId) => {
    try {
      const counterparty =
        await CounterpartyService.getCounterparty(counterpartyId);
      const mappedData = CounterpartyMapper.toFormData(counterparty);

      setCounterpartyData(mappedData);

      setModalState((prev) => ({
        ...prev,
        mode: "edit",
        selectedId: counterpartyId,
        initialData: mappedData,
        showConfirm: false,
      }));
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleEditCounterparty = async (
    counterpartyId = modalState.selectedId,
  ) => {
    try {
      const request = CounterpartyMapper.toEditRequest(counterpartyData);

      await CounterpartyService.editCounterparty(counterpartyId, request);
      await refreshCounterparties();

      evictModalState();
      setNotification({
        type: "success",
        message: "Інформацію про контрагента оновлено.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenDeleteModal = async (counterpartyId) => {
    try {
      const counterparty =
        await CounterpartyService.getCounterparty(counterpartyId);

      if (!counterparty) {
        setNotification({
          type: "error",
          message: "Контрагента не існує в системі.",
        });
        return;
      }

      setCounterpartyData(CounterpartyMapper.toViewRequest(counterparty));

      setModalState((prev) => ({
        ...prev,
        mode: "delete",
        selectedId: counterpartyId,
        initialData: null,
        showConfirm: false,
      }));
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleDeleteCounterparty = async (
    counterpartyId = modalState.selectedId,
  ) => {
    try {
      await CounterpartyService.deleteCounterparty(counterpartyId);
      await refreshCounterparties();
      evictModalState();

      setNotification({
        type: "success",
        message: "Контрагента було видалено з бази підприємства.",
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
    handleCreateCounterparty,
    handleDeleteCounterparty,
    handleEditCounterparty,
    handleOpenCreateModal,
    handleOpenEditModal,
    handleOpenDeleteModal,
  };
}
