import CategoryMapper from "../../components/mappers/catalog/CategoryMapper";
import ProductMapper from "../../components/mappers/catalog/ProductMapper";
import ProductService from "../../services/ProductService";

/**
 * Хук, що використовується для керування подіями та
 * повторного використання логіки роботи з модальними вікнами, сповіщеннями
 */
export default function useCategoryEventHandler({
  categoryData,
  setCategoryData,
  setRows,
  setNotification,
  setModalMode,
  setInitialCategoryData = () => {},
  setSelectedCategoryId,
}) {
  const handleOpenCreateModal = async () => {
    const emptyData = CategoryMapper.toFormData();

    setCategoryData(emptyData);
    setInitialCategoryData(emptyData);
    setModalMode("create");
  };

  const handleCreateCategory = async () => {
    try {
      const request = CategoryMapper.toCreateRequest(categoryData);
      await ProductService.createCategory(request);

      setModalMode(null);
      setCategoryData(ProductMapper.toFormData());

      const categories = await ProductService.getCategories();
      const sorted = [...categories].sort((a, b) => a.id - b.id);
      setRows(CategoryMapper.toTableRows(sorted));

      setInitialCategoryData(null);

      setNotification({
        type: "success",
        message: `Категорію успішно створено.`,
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

      setSelectedCategoryId(categoryId);
      setCategoryData(CategoryMapper.toViewRequest(category));
      setModalMode("view");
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
      setInitialCategoryData(mappedData);
      setSelectedCategoryId(categoryId);

      setModalMode("edit");
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleEditCategory = async (categoryId) => {
    try {
      const req = CategoryMapper.toEditRequest(categoryData);
      await ProductService.editCategory(categoryId, req);

      setModalMode(null);
      setCategoryData(ProductMapper.toFormData());
      setInitialCategoryData(null);

      const categories = await ProductService.getCategories();
      const sorted = [...categories].sort((a, b) => a.id - b.id);
      setRows(CategoryMapper.toTableRows(sorted));

      setNotification({
        type: "success",
        message: `Деталі категорії успішно змінено.`,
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

      if (category != null) {
        setSelectedCategoryId(categoryId);
        setModalMode("delete");
        return;
      }

      setNotification({
        type: "error",
        message: "Категорії не існує в системі.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleDeleteCategory = async (categoryId) => {
    try {
      await ProductService.deleteCategory(categoryId);
      setModalMode(null);

      const categories = await ProductService.getCategories();
      const sorted = [...categories].sort((a, b) => a.id - b.id);
      setRows(CategoryMapper.toTableRows(sorted));

      setNotification({
        type: "success",
        message: `Категорію було видалено з бази підприємства.`,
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
