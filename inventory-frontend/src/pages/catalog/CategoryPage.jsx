import { useEffect, useState } from "react";
import ProductService from "../../services/catalog/ProductService";
import CategoryMapper from "../../mappers/catalog/CategoryMapper";
import FormModal from "../../components/modals/FormModal";
import useCategoryEventHandler from "../../hooks/catalog/useCategoryEventHandler";
import Notification from "../../components/ui/Notification";
import ConfirmModal from "../../components/modals/ConfirmModal";
import CategoryForm from "../../components/forms/catalog/CategoryForm";
import CategoryDetails from "../../components/forms/catalog/CategoryDetails";
import PageLayout from "../../components/ui/PageLayout";

/**
 * Сторінка обліку категорій товарних позицій підприємства
 */
export default function CategoryPage() {
  const cols = [
    "Ідентифікатор категорії",
    "Назва категорії",
    "Час створення",
    "Автор",
  ];

  const [tableState, setTableState] = useState({
    rows: [],
    search: "",
    currentPage: 0,
    itemsPerPage: 5,
    totalPages: 0,
    totalElements: 0
  });

  const [modalState, setModalState] = useState({
    mode: null,
    selectedId: null,
    initialData: null,
    showConfirm: false,
  });

  const [categoryData, setCategoryData] = useState(CategoryMapper.toFormData());

  const [notification, setNotification] = useState(null);
  const [loading, setLoading] = useState(false);

  useEffect(() => {
    async function loadCategories() {
      
      setLoading(true);
      
      try {
        const request = await ProductService.getCategories(
          tableState.currentPage,
          tableState.itemsPerPage,
          tableState.search
        );

        setTableState((prev) => ({
          ...prev,
          rows: CategoryMapper.toTableRows(request.content),
          totalPages: request.page.totalPages,
          totalElements: request.page.totalElements
        }));
      } catch {
        setNotification({
          type: "error",
          message: "Не вдалося завантажити категорії товарів."
        })
      } finally {
        setLoading(false);
      }
    }

    loadCategories();
  }, [
    tableState.currentPage,
    tableState.itemsPerPage,
    tableState.search
  ]);

  const {
    handleOpenCreateModal,
    handleCreateCategory,
    handleOpenViewModal,
    handleOpenEditModal,
    handleEditCategory,
    handleDeleteCategory,
    handleOpenDeleteModal,
  } = useCategoryEventHandler({
    categoryData,
    setCategoryData,
    tableState,
    setTableState,
    setNotification,
    modalState,
    setModalState,
  });

  const isFormValid = (categoryData.title ?? "").trim() !== "";

  const hasChanges =
    modalState.initialData !== null &&
    JSON.stringify(categoryData) !== JSON.stringify(modalState.initialData);

  const resetModal = () => {
    setModalState({
      mode: null,
      selectedId: null,
      initialData: null,
      showConfirm: false,
    });
  };

  return (
    <>
      {notification && (
        <Notification
          type={notification.type}
          errors={notification.errors}
          message={notification.message}
          onClose={() => setNotification(null)}
        />
      )}

      <FormModal
        isOpen={modalState.mode !== null}
        size="md"
        title={
          {
            create: "Створення категорії",
            edit: "Редагування категорії",
            view: "Інформація про категорію",
            delete: "Видалення категорії",
          }[modalState.mode]
        }
        description={
          {
            create: "Вкажіть деталі про категорію",
            edit: `Оновлення категорії товару`,
            view: `Огляд категорії товару`,
            delete: `Ви дійсно бажаєте видалити категорію?`,
          }[modalState.mode]
        }
        showSubmit={modalState.mode !== "view"}
        submitText={modalState.mode === "delete" ? "Видалити" : "Зберегти"}
        isSubmitDisabled={
          modalState.mode !== "delete" &&
          modalState.mode !== "view" &&
          !isFormValid
        }
        onSubmit={
          modalState.mode === "create"
            ? handleCreateCategory
            : modalState.mode === "edit"
              ? () => handleEditCategory(modalState.selectedId)
              : modalState.mode === "delete"
                ? () => handleDeleteCategory(modalState.selectedId)
                : undefined
        }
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
            return;
          }

          resetModal();
        }}
      >
        {(modalState.mode === "create" || modalState.mode === "edit") && (
          <CategoryForm
            categoryData={categoryData}
            setCategoryData={setCategoryData}
            isEdit={modalState.mode === "edit"}
            isCreate={modalState.mode === "create"}
          />
        )}

        {modalState.mode === "view" && (
          <CategoryDetails categoryData={categoryData} />
        )}

        {modalState.mode === "delete" && (
          <p>Цю дію неможливо буде скасувати.</p>
        )}
      </FormModal>

      <ConfirmModal
        isOpen={modalState.showConfirm}
        title="Скасування змін"
        description="Усі зміни, що були внесені до цієї форми не зберігаються. Чи бажаєте продовжити?"
        onConfirm={() => {
          setCategoryData(CategoryMapper.toFormData());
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
        title={"Категорії товарів"}
        description={"Облік категорій товарів підприємства"}
        tableState={tableState}
        setTableState={setTableState}
        cols={cols}
        rows={tableState.rows}
        buttons={{
            create: "Створити категорію"
        }}
        displayButtons={{
            view: true,
            edit: true,
            delete: true
        }}
        onAction={{
            create: handleOpenCreateModal,
            edit: handleOpenEditModal,
            view: handleOpenViewModal,
            delete: handleOpenDeleteModal,
        }}
        loading={loading}
        />
    </>
  );
}
