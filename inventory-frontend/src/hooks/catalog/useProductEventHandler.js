import ProductMapper from "../../mappers/catalog/ProductMapper";
import ProductService from "../../services/catalog/ProductService";

/**
 * Хук для керування подіями товарними позиціями.
 * @param counterpartyData - дані товару
 * @param setCounterpartyData - функція оновлення даних товару
 * @param setTableState - функція оновлення даних таблиці товарними позиціями
 * @param setNotification - функція створення сповіщення про виконання операцій
 * @param modalState - дані модального вікна
 * @param setModalState - функція оновлення даних модального вікна
 * @returns функції для створення, редагування, перегляду та видалення товарної позиції
 */
export default function useProductEventHandler({
  productData,
  setProductData,
  setTableState,
  setNotification,
  modalState,
  setModalState,
}) {
  const resetModal = () => {
    setModalState({
      mode: null,
      selectedId: null,
      initialData: null,
      showConfirm: false,
    });
  };

  const refreshProducts = async () => {
    const products = await ProductService.getProducts();
    const sorted = [...products].sort((a, b) => a.id - b.id);

    setTableState((prev) => ({
      ...prev,
      rows: ProductMapper.toTableRows(sorted),
    }));
  };

  const handleOpenCreateModal = () => {
    const emptyData = ProductMapper.toFormData();

    setProductData(emptyData);

    setModalState({
      mode: "create",
      selectedId: null,
      initialData: emptyData,
      showConfirm: false,
    });
  };

  const handleCreateProduct = async () => {
    try {
      const request = ProductMapper.toCreateRequest(productData);

      await ProductService.createProduct(request);
      await refreshProducts();

      setProductData(ProductMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Товар ${productData.sku} успішно створено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenViewModal = async (productId) => {
    try {
      const product = await ProductService.getProduct(productId);
      const mappedData = ProductMapper.toViewRequest(product);

      setProductData(mappedData);

      setModalState({
        mode: "view",
        selectedId: productId,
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

  const handleOpenEditModal = async (productId) => {
    try {
      const product = await ProductService.getProduct(productId);
      const mappedData = ProductMapper.toFormData(product);

      setProductData(mappedData);

      setModalState({
        mode: "edit",
        selectedId: productId,
        initialData: mappedData,
        showConfirm: false,
      });

      console.log("Product from API:", product);
      console.log("Mapped data:", mappedData);
      console.log("Categories:", product.categoryId);

    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleEditProduct = async (productId = modalState.selectedId) => {
    try {
      const request = ProductMapper.toEditRequest(productData);

      await ProductService.editProduct(productId, request);
      await refreshProducts();

      setProductData(ProductMapper.toFormData());
      resetModal();

      setNotification({
        type: "success",
        message: `Деталі товару ${productData.sku} успішно змінено.`,
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
        errors: error.errors,
      });
    }
  };

  const handleOpenDeleteModal = async (productId) => {
    try {
      const product = await ProductService.getProduct(productId);

      if (!product) {
        setNotification({
          type: "error",
          message: "Товару не існує в системі.",
        });
        return;
      }

      setModalState({
        mode: "delete",
        selectedId: productId,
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

  const handleDeleteProduct = async (productId = modalState.selectedId) => {
    try {
      await ProductService.deleteProduct(productId);
      await refreshProducts();

      resetModal();

      setNotification({
        type: "success",
        message: `Товар №${productId} було видалено з бази підприємства.`,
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
    resetModal,
    handleOpenCreateModal,
    handleCreateProduct,
    handleOpenViewModal,
    handleOpenEditModal,
    handleEditProduct,
    handleDeleteProduct,
    handleOpenDeleteModal,
  };
}
