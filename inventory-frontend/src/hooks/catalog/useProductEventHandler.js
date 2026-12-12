import ProductMapper from "../../components/mappers/catalog/ProductMapper";
import ProductService from "../../services/ProductService";

/**
 * Хук, що використовується для керування подіями та
 * повторного використання логіки роботи з модальними вікнами, сповіщеннями
 */
export default function useProductEventHandler({
  productData,
  setProductData,
  setRows,
  setNotification,
  setModalMode,
  setInitialProductData = () => {},
  setSelectedProductId,
}) {
  const handleOpenCreateModal = async () => {
    const emptyData = ProductMapper.toFormData();

    setProductData(emptyData);
    setInitialProductData(emptyData);
    setModalMode("create");
  };

  const handleCreateProduct = async () => {
    try {
      const req = ProductMapper.toCreateRequest(productData);
      await ProductService.createProduct(req);

      setModalMode(null);
      setProductData(ProductMapper.toFormData());

      const products = await ProductService.getProducts();
      const sorted = [...products].sort((a, b) => a.id - b.id);
      setRows(ProductMapper.toTableRows(sorted));

      setInitialProductData(null);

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

      setSelectedProductId(productId);
      setProductData(ProductMapper.toViewRequest(product));
      setModalMode("view");
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleOpenEditModal = async (productId) => {
    try {
      const product = await ProductService.getProduct(productId);
      const mappedData = ProductMapper.toFormData(product);

      setProductData(mappedData);
      setInitialProductData(mappedData);
      setSelectedProductId(productId);

      setModalMode("edit");
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleEditProduct = async (productId) => {
    try {
      const req = ProductMapper.toEditRequest(productData);
      await ProductService.editProduct(productId, req);

      setModalMode(null);
      setProductData(ProductMapper.toFormData());
      setInitialProductData(null);

      const products = await ProductService.getProducts();
      const sorted = [...products].sort((a, b) => a.id - b.id);
      setRows(ProductMapper.toTableRows(sorted));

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

      if (product != null) {
        setSelectedProductId(productId);
        setModalMode("delete");
        return;
      }

      setNotification({
        type: "error",
        message: "Товару не існує в системі.",
      });
    } catch (error) {
      setNotification({
        type: "error",
        message: error.message,
      });
    }
  };

  const handleDeleteProduct = async (productId) => {
    try {
      await ProductService.deleteProduct(productId);
      setModalMode(null);

      const products = await ProductService.getProducts();
      const sorted = [...products].sort((a, b) => a.id - b.id);
      setRows(ProductMapper.toTableRows(sorted));

      setNotification({
        type: "success",
        message: `Товар ${productData.sku} було видалено з бази підприємства.`,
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
    handleCreateProduct,
    handleOpenViewModal,
    handleOpenEditModal,
    handleEditProduct,
    handleDeleteProduct,
    handleOpenDeleteModal,
  };
}
