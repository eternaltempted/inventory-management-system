import { useEffect, useState } from "react";
import Header from "../../components/header/Header";
import Table from "../../components/ui/Table";
import ProductService from "../../services/ProductService";
import CategoryMapper from "../../mappers/catalog/CategoryMapper";
import FormModal from "../../components/modals/FormModal";
import useCategoryEventHandler from "../../hooks/catalog/useCategoryEventHandler";
import Notification from "../../components/ui/Notification";
import ConfirmModal from "../../components/modals/ConfirmModal";
import CategoryForm from "../../components/forms/catalog/CategoryForm";
import CategoryDetails from "../../components/forms/catalog/CategoryDetails";

export default function CategoryPage() {
  const [rows, setRows] = useState([]);
  const cols = [
    "Ідентифікатор категорії",
    "Назва категорії",
    "Час створення",
    "Автор",
  ];

  const [modalMode, setModalMode] = useState(null);
  const [showConfirmModal, setShowConfirmModal] = useState(false);

  const [searchValue, setSearchValue] = useState("");
  const filteredRows = rows.filter((row) =>
    row.some((cell) =>
      String(cell ?? "")
        .toLowerCase()
        .includes(searchValue.toLowerCase()),
    ),
  );

  const [currentPage, setCurrentPage] = useState(1);
  const [itemsPerPage] = useState(5);

  const totalPages = Math.ceil(filteredRows.length / itemsPerPage);
  const startIndex = (currentPage - 1) * itemsPerPage;
  const currentRows = filteredRows.slice(startIndex, startIndex + itemsPerPage);

  const [initialCategoryData, setInitialCategoryData] = useState(null);
  const [selectedCategoryId, setSelectedCategoryId] = useState(null);

  const [notification, setNotification] = useState(null);

  useEffect(() => {
    async function fetchCategories() {
      try {
        const categories = await ProductService.getCategories();
        setRows(CategoryMapper.toTableRows(categories));
      } catch (error) {
        console.error(error);
      }
    }
    fetchCategories();
  }, []);

  const [categoryData, setCategoryData] = useState({
    title: "",
  });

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
    setRows,
    setNotification,
    setModalMode,
    setInitialCategoryData,
    setSelectedCategoryId,
  });

  const isFormValid = (categoryData.title ?? "").trim() !== "";

  const hasChanges =
    initialCategoryData !== null &&
    JSON.stringify(categoryData) !== JSON.stringify(initialCategoryData);

  const getVisiblePages = () => {
    const pages = [];
    const delta = 2;

    if (currentPage > delta + 1) {
      pages.push(1, "...");
    }

    for (
      let page = Math.max(1, currentPage - delta);
      page <= Math.min(totalPages, currentPage + delta);
      page++
    ) {
      pages.push(page);
    }

    if (currentPage < totalPages - delta) {
      pages.push("...", totalPages);
    }

    return pages;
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
        isOpen={modalMode !== null}
        title={
          {
            create: "Створення категорії",
            edit: "Редагування категорії",
            view: "Інформація про категорію",
            delete: "Видалення категорії",
          }[modalMode]
        }
        description={
          {
            create: "Вкажіть деталі про категорію",
            edit: `Оновлення категорії товару "${initialCategoryData?.title}"`,
            view: `Огляд категорії товару "${categoryData.categoryTitle}"`,
            delete: `Ви дійсно бажаєте видалити категорію "${categoryData.title}"?`,
          }[modalMode]
        }
        showSubmit={modalMode !== "view"}
        submitText={modalMode === "delete" ? "Видалити" : "Зберегти"}
        isSubmitDisabled={
          modalMode !== "delete" && modalMode !== "view" && !isFormValid
        }
        onSubmit={
          modalMode === "create"
            ? handleCreateCategory
            : modalMode === "edit"
              ? () => handleEditCategory(selectedCategoryId)
              : modalMode === "delete"
                ? () => handleDeleteCategory(selectedCategoryId)
                : undefined
        }
        onClose={() => {
          if (modalMode === "view" || modalMode === "delete") {
            setModalMode(null);
            return;
          }

          if (hasChanges) {
            setShowConfirmModal(true);
            return;
          }

          setInitialCategoryData(null);
          setModalMode(null);
        }}
      >
        {(modalMode === "create" || modalMode === "edit") && (
          <CategoryForm
            categoryData={categoryData}
            setCategoryData={setCategoryData}
            isEdit={modalMode === "edit"}
            isCreate={modalMode === "create"}
          />
        )}

        {modalMode === "view" && (
          <CategoryDetails categoryData={categoryData} />
        )}

        {modalMode === "delete" && <p>Цю дію неможливо буде скасувати.</p>}
      </FormModal>

      <ConfirmModal
        isOpen={showConfirmModal}
        title="Скасування змін"
        description="Усі зміни, що були внесені до цієї форми не зберігаються. Чи бажаєте продовжити?"
        onSubmit={() => {
          setCategoryData(CategoryMapper.toFormData());
          setInitialCategoryData(null);
          setModalMode(null);
          setSelectedCategoryId(null);
          setShowConfirmModal(false);
        }}
        onClose={() => setShowConfirmModal(false)}
      />

      <Header />
      <div className="p-12 flex flex-col flex-wrap gap-12 ">
        <div className="flex flex-row justify-between">
          <div className="flex flex-col">
            <h2 className="text-xl font-bold">Категорії товарів</h2>
            <p>Облік категорій товарів підприємства</p>
          </div>
          <div className="flex flex-row flex-wrap gap-4 items-center">
            <button
              type="button"
              onClick={handleOpenCreateModal}
              className="btn btn-primary"
            >
              Додати категорію
            </button>
          </div>
        </div>

        <div className="py-4 bg-white rounded-sm px-8 border-solid border border-gray-300">
          <div className="flex flex-row gap-4 py-4">
            <label className="input">
              <svg
                className="h-[1em] opacity-50"
                xmlns="http://www.w3.org/2000/svg"
                viewBox="0 0 24 24"
              >
                <g
                  strokeLinejoin="round"
                  strokeLinecap="round"
                  strokeWidth="2.5"
                  fill="none"
                  stroke="currentColor"
                >
                  <circle cx="11" cy="11" r="8"></circle>
                  <path d="m21 21-4.3-4.3"></path>
                </g>
              </svg>
              <input
                onChange={(e) => {
                  setSearchValue(e.target.value);
                  setCurrentPage(1);
                }}
                type="search"
                required
                placeholder="Пошук"
              />
            </label>
          </div>
          <Table
            cols={cols}
            rows={currentRows}
            onEdit={handleOpenEditModal}
            onView={handleOpenViewModal}
            onDelete={handleOpenDeleteModal}
          />

          <div className="flex flex-col justify-center items-center gap-2 mt-6">
            <div className="flex justify-center items-center gap-2 mt-6">
              <button
                className="btn btn-sm"
                disabled={currentPage === 1}
                onClick={() => setCurrentPage((prev) => prev - 1)}
              >
                Попередня
              </button>

              {getVisiblePages().map((page, index) =>
                page === "..." ? (
                  <span key={`dots-${index}`} className="px-2">
                    ...
                  </span>
                ) : (
                  <button
                    key={page}
                    className={`btn btn-sm ${
                      currentPage === page ? "btn-primary" : "btn-outline"
                    }`}
                    onClick={() => setCurrentPage(page)}
                  >
                    {page}
                  </button>
                ),
              )}

              <button
                className="btn btn-sm"
                disabled={currentPage === totalPages || totalPages === 0}
                onClick={() => setCurrentPage((prev) => prev + 1)}
              >
                Наступна
              </button>
            </div>

            <p className="text-sm text-gray-500 mt-2">
              Показано {filteredRows.length === 0 ? 0 : startIndex + 1}–
              {Math.min(startIndex + itemsPerPage, filteredRows.length)} з{" "}
              {filteredRows.length} товарів
            </p>
          </div>
        </div>
      </div>
    </>
  );
}
