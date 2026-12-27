import MeasureMapper from "../../mappers/catalog/MeasureMapper";
import ProductService from "../../services/catalog/ProductService";

/**
 * Хук для керування подіями одиниць виміру.
 * @param measureData - дані одиниці виміру
 * @param setMeasureData - функція оновлення даних одиниці виміру
 * @param tableState - стан таблиці одиниць виміру
 * @param setTableState - функція оновлення даних таблиці одиниць виміру
 * @param setNotification - функція створення сповіщення про виконання операцій
 * @param setModalMode - поточний режим модального вікна
 * @param setInitialMeasureData - функція оновлення початкових даних модального вікна
 * @param setSelectedMeasureId - функція оновлення обраного ідентифікатора одиниці виміру
 * @returns функції для створення, редагування, перегляду та видалення одиниць виміру
 */
export default function useMeasureEventHandler({
  measureData,
  setMeasureData,
  tableState,
  setTableState,
  setNotification,
  setModalMode,
  setInitialMeasureData = () => {},
  setSelectedMeasureId,
}) {

  const refreshMeasures = async () => {
    const request = await ProductService.getUnitMeasures(
      tableState.currentPage, tableState.itemsPerPage, tableState.search
    );

    setTableState((prev) => ({
      ...prev,
      rows: MeasureMapper.toTableRows(request.content),
      totalPages: request.page.totalPages,
      totalElements: request.page.totalElements,
    }));
  };


  const handleOpenCreateModal = async () => {
    const emptyData = MeasureMapper.toFormData();

    setMeasureData(emptyData);
    setInitialMeasureData(emptyData);
    setModalMode("create");
  };

  const handleCreateMeasure = async () => {
    try {
      const request = MeasureMapper.toCreateRequest(measureData);
      await ProductService.createUnitMeasure(request);

      setModalMode(null);
      setMeasureData(MeasureMapper.toFormData());
      setInitialMeasureData(null);

      refreshMeasures();

      setNotification({
        type: "success",
        message: `Одиницю виміру успішно створено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenViewModal = async (measureId) => {
    try {
      const measure = await ProductService.getUnitMeasure(measureId);

      setSelectedMeasureId(measureId);
      setMeasureData(MeasureMapper.toViewRequest(measure));
      setModalMode("view");
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleOpenEditModal = async (measureId) => {
    try {
      const measure = await ProductService.getUnitMeasure(measureId);
      const mappedData = MeasureMapper.toFormData(measure);

      setMeasureData(mappedData);
      setInitialMeasureData(mappedData);
      setSelectedMeasureId(measureId);

      setModalMode("edit");
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleEditMeasure = async (measureId) => {
    try {
      const req = MeasureMapper.toEditRequest(measureData);
      await ProductService.editUnitMeasure(measureId, req);

      setModalMode(null);
      setMeasureData(MeasureMapper.toFormData());
      setInitialMeasureData(null);

      refreshMeasures();

      setNotification({
        type: "success",
        message: `Деталі одиниці виміру успішно змінено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenDeleteModal = async (measureId) => {
    try {
      const measure = await ProductService.getUnitMeasure(measureId);

      if (measure != null) {
        setSelectedMeasureId(measureId);
        setModalMode("delete");
        return;
      }

      setNotification({
        type: "error",
        message: "Одиниці виміру не існує в системі.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleDeleteMeasure = async (measureId) => {
    try {
      await ProductService.deleteUnitMeasure(measureId);
      setModalMode(null);

      refreshMeasures();

      setNotification({
        type: "success",
        message: `Одиницю виміру було видалено з бази підприємства.`,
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
    handleCreateMeasure,
    handleOpenViewModal,
    handleOpenEditModal,
    handleEditMeasure,
    handleDeleteMeasure,
    handleOpenDeleteModal,
  };
}
