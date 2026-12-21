
import { useEffect, useState } from "react";
import ProductService from "../../services/catalog/ProductService";
import ProductMapper from "../../mappers/catalog/ProductMapper";
import CategoryMapper from "../../mappers/catalog/CategoryMapper";
import MeasureMapper from "../../mappers/catalog/MeasureMapper";

import FormModal from "../../components/modals/FormModal";
import ConfirmModal from "../../components/modals/ConfirmModal";
import Notification from "../../components/ui/Notification";

import useProductEventHandler from "../../hooks/catalog/useProductEventHandler";
import ProductForm from "../../components/forms/catalog/ProductForm";
import ProductDetails from "../../components/forms/catalog/ProductDetails";
import PageLayout from "../../components/ui/PageLayout";

/**
 * Сторінка обліку товарних одиниць підприємства
 */
export default function ProductPage() {
  const [tableState, setTableState] = useState({
    rows: [],
    search: "",
    currentPage: 1,
    itemsPerPage: 10,
  });

  const [modalState, setModalState] = useState({
    mode: null,
    selectedId: null,
    initialData: null,
    showConfirm: false,
  });

  const [notification, setNotification] = useState(null);
  const [categories, setCategories] = useState([]);
  const [measures, setMeasures] = useState([]);
  const [productData, setProductData] = useState(
    ProductMapper.toFormData()
  );

  const cols = [
    "ID",
    "Код SKU",
    "Назва",
    "Опис товару",
    "Категорія",
    "Одиниця виміру",
    "Ціна за одиницю",
  ];

  useEffect(() => {
    async function loadData() {
      try {
        const [products, categoriesData, measuresData] =
          await Promise.all([
            ProductService.getProducts(),
            ProductService.getCategories(),
            ProductService.getUnitMeasures(),
          ]);

        const sortedProducts = [...products].sort(
          (a, b) => a.id - b.id
        );

        setTableState((prev) => ({
          ...prev,
          rows: ProductMapper.toTableRows(sortedProducts),
        }));

        setCategories(CategoryMapper.from(categoriesData));
        setMeasures(MeasureMapper.from(measuresData));
      } catch (error) {
        setNotification({
          type: 'error',
          message: "Не вдалося завантажити товарні позиції та їх довідники."
        });
      }
    }

    loadData();
  }, []);

const {
    resetModal,
    handleOpenCreateModal,
    handleCreateProduct,
    handleOpenEditModal,
    handleOpenViewModal,
    handleEditProduct,
    handleDeleteProduct,
    handleOpenDeleteModal,
} = useProductEventHandler({
    productData,
    setProductData,
    setTableState,
    setNotification,
    modalState,
    setModalState,
});
  const isFormValid =
    (productData.sku ?? "").trim() !== "" &&
    (productData.name ?? "").trim() !== "" &&
    productData.categoryId !== "" &&
    productData.unitMeasureId !== "" &&
    productData.unitPrice !== "";

  const hasChanges =
    modalState.initialData !== null &&
    JSON.stringify(productData) !== JSON.stringify(modalState.initialData);

    const filteredRows = tableState.rows.filter((row) =>
    row.some((cell) =>
      String(cell ?? "")
        .toLowerCase()
        .includes(tableState.search.toLowerCase()),
    ),
  );

  const startIndex = (tableState.currentPage - 1) * tableState.itemsPerPage;

  const currentRows = filteredRows.slice(
    startIndex,
    startIndex + tableState.itemsPerPage,
  );

  return (
    <>
      {notification && (
        <Notification
          message={notification.message}
          errors={notification.errors}
          type={notification.type}
          onClose={() => setNotification(null)}
        />
      )}

      <FormModal
        isOpen={modalState.mode !== null}
        title={{
          create: "Додавання товару",
          edit: "Редагування товару",
          view: "Інформація про товар",
          delete: "Видалення товару",
        }[modalState.mode]}
        description={{
          create: "Вкажіть деталі про товар",
          edit: "Оновіть інформацію про товар",
          view: `Огляд товарної позиції ${productData.sku}`,
          delete: `Ви дійсно бажаєте видалити товар ${productData.sku}?`,
        }[modalState.mode]}
        showSubmit={modalState.mode !== "view"}
        submitText={modalState.mode === "delete" ? "Видалити" : "Зберегти"}
        isSubmitDisabled={
          modalState.mode !== "delete" &&
          modalState.mode !== "view" &&
          !isFormValid
        }
        onSubmit={{
          create: handleCreateProduct,
          edit: () => handleEditProduct(modalState.selectedId),
          delete: () => handleDeleteProduct(modalState.selectedId),
        }[modalState.mode]}
        onClose={() => {
          if (modalState.mode === "view" || modalState.mode === "delete") {
            resetModal();
            return;
          }

          if (hasChanges) {
            setModalState((prev) => ({
              ...prev,
              showConfirm: true,
            }));
          } else {
            resetModal();
          }
        }}
      >
        {(modalState.mode === "create" || modalState.mode === "edit") && (
          <ProductForm
            productData={productData}
            setProductData={setProductData}
            categories={categories}
            measures={measures}
            isEdit={modalState.mode === "edit"}
            isCreate={modalState.mode === "create"}
          />
        )}

        {modalState.mode === "view" && (
          <ProductDetails productData={productData} />
        )}

        {modalState.mode === "delete" && (
          <p>Цю дію неможливо буде скасувати.</p>
        )}
      </FormModal>

      <ConfirmModal
        isOpen={modalState.showConfirm}
        title="Скасування змін"
        description="Усі зміни, внесені до цієї форми, буде втрачено. Чи бажаєте продовжити?"
        onConfirm={() => {
          setProductData(ProductMapper.toFormData());
          resetModal();
        }}
        onCancel={() =>
          setModalState((prev) => ({
            ...prev,
            showConfirm: false,
          }))
        }
      />

      <PageLayout
        title="Облік товарних позицій"
        description="Облік товарів підприємства"
        buttons={{
          create: "Створити товар",
        }}
        displayButtons={{
            view: true,
            edit: true,
            delete: true
        }}
        tableState={tableState}
        setTableState={setTableState}
        cols={cols}
        rows={currentRows}
        onAction={{
          create: handleOpenCreateModal,
          view: handleOpenViewModal,
          edit: handleOpenEditModal,
          delete: handleOpenDeleteModal,
        }}
      />
    </>
  );
}
