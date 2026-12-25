import CategoryMapper from "../../mappers/catalog/CategoryMapper";
import ProductService from "../../services/catalog/ProductService";

/**
 * Хук для керування подіями категорій товарних позицій.
 * @param categoryData - дані категорії
 * @param setCategoryData - функція оновлення даних категорії
 * @param tableState - дані таблиці категорій
 * @param setTableState - функція оновлення даних таблиці категорій 
 * @param setNotification - функція створення сповіщення про виконання операцій
 * @param modalState - дані модального вікна
 * @param setModalState - функція оновлення даних модального вікна
 * @returns функції для створення, редагування, перегляду та видалення категорій товарів
 */
export default function useCategoryEventHandler({
  categoryData,
  setCategoryData,
  tableState,
  setTableState,
  setNotification,
  modalState,
  setModalState,
}) {
  const refreshCategories = async () => {
    const request = await ProductService.getCategories(
      tableState.currentPage,
      tableState.itemsPerPage,
      tableState.search
    )

    setTableState((prev) => ({
      ...prev,
      rows: CategoryMapper.toTableRows(request.content),
      totalPages: request.page.totalPages,
      totalElements: request.page.totalElements,
    }));
  };

  const handleOpenCreateModal = () => {
    const emptyData = CategoryMapper.toFormData();

    setCategoryData(emptyData);

    setModalState((prev) => ({
      ...prev,
      mode: "create",
      selectedId: null,
      initialData: emptyData,
      showConfirm: false,
    }));
  };

  const handleCreateCategory = async () => {
    try {
      const request = CategoryMapper.toCreateRequest(categoryData);

      await ProductService.createCategory(request);
      refreshCategories();

      setCategoryData(CategoryMapper.toFormData());

      setModalState({
        mode: null,
        selectedId: null,
        initialData: null,
        showConfirm: false,
      });

      setNotification({
        type: "success",
        message: "Категорію успішно створено.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenViewModal = async (categoryId) => {
    try {
      const category = await ProductService.getCategory(categoryId);

      setCategoryData(CategoryMapper.toViewRequest(category));

      setModalState((prev) => ({
        ...prev,
        mode: "view",
        selectedId: categoryId,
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

  const handleOpenEditModal = async (categoryId) => {
    try {
      const category = await ProductService.getCategory(categoryId);
      const mappedData = CategoryMapper.toFormData(category);

      setCategoryData(mappedData);

      setModalState((prev) => ({
        ...prev,
        mode: "edit",
        selectedId: categoryId,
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

  const handleEditCategory = async (categoryId = modalState.selectedId) => {
    try {
      const request = CategoryMapper.toEditRequest(categoryData);

      await ProductService.editCategory(categoryId, request);
      await refreshCategories();

      setCategoryData(CategoryMapper.toFormData());

      setModalState({
        mode: null,
        selectedId: null,
        initialData: null,
        showConfirm: false,
      });

      setNotification({
        type: "success",
        message: "Деталі категорії успішно змінено.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenDeleteModal = async (categoryId) => {
    try {
      const category = await ProductService.getCategory(categoryId);

      if (!category) {
        setNotification({
          type: "error",
          message: "Категорії не існує в системі.",
        });
        return;
      }

      setCategoryData(CategoryMapper.toViewRequest(category));

      setModalState((prev) => ({
        ...prev,
        mode: "delete",
        selectedId: categoryId,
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

  const handleDeleteCategory = async (categoryId = modalState.selectedId) => {
    try {
      await ProductService.deleteCategory(categoryId);
      await refreshCategories();

      setModalState({
        mode: null,
        selectedId: null,
        initialData: null,
        showConfirm: false,
      });

      setNotification({
        type: "success",
        message: "Категорію було видалено з бази підприємства.",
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
    handleCreateCategory,
    handleOpenViewModal,
    handleOpenEditModal,
    handleEditCategory,
    handleDeleteCategory,
    handleOpenDeleteModal,
  };
}
