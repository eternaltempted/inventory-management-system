import { useEffect, useState } from "react";
import ProductService from "../../services/ProductService";
import MeasureMapper from "../../mappers/catalog/MeasureMapper";
import Table from "../../components/ui/Table";
import Header from "../../components/header/Header";
import useMeasureEventHandler from "../../hooks/catalog/useMeasureEventHandler";
import Notification from "../../components/ui/Notification";
import FormModal from "../../components/modals/FormModal";
import MeasureForm from "../../components/forms/catalog/MeasureForm";
import ConfirmModal from "../../components/modals/ConfirmModal";
import MeasureDetails from "../../components/forms/catalog/MeasureDetails";

export default function MeasurePage() {
  const [rows, setRows] = useState([]);
  const cols = ["Ідентифікатор", "Назва одиниці", "Символ одиниці"];

  const [measureData, setMeasureData] = useState({
    measureName: "",
    measureSymbol: "",
  });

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

  const [selectedMeasureId, setSelectedMeasureId] = useState(null);
  const [initialMeasureData, setInitialMeasureData] = useState(null);
  const [notification, setNotification] = useState(null);

  const {
    handleCreateMeasure,
    handleDeleteMeasure,
    handleEditMeasure,
    handleOpenCreateModal,
    handleOpenDeleteModal,
    handleOpenEditModal,
    handleOpenViewModal,
  } = useMeasureEventHandler({
    measureData,
    setMeasureData,
    setRows,
    setNotification,
    setModalMode,
    setInitialMeasureData,
    setSelectedMeasureId,
  });

  {
    /* Завантаження одиниць виміру в асинхронному потоці */
  }
  useEffect(() => {
    async function loadMeasures() {
      try {
        const measures = await ProductService.getUnitMeasures();
        const sortedById = [...measures].sort((a, b) => a.id - b.id);
        setRows(MeasureMapper.toTableRows(sortedById));
      } catch (error) {
        console.log(error);
      }
    }

    loadMeasures();
  }, []);

  const isFormValid =
    (measureData.measureName ?? "").trim() !== "" &&
    (measureData.measureSymbol ?? "").trim() !== "";

  const hasChanges =
    initialMeasureData !== null &&
    JSON.stringify(measureData) !== JSON.stringify(initialMeasureData);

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
          message={notification.message}
          errors={notification.errors}
          onClose={() => setNotification(null)}
        />
      )}

      <FormModal
        isOpen={modalMode !== null}
        isSubmitDisabled={
          modalMode !== "delete" && modalMode !== "view" && !isFormValid
        }
        showSubmit={modalMode !== "view"}
        submitText={modalMode === "delete" ? "Видалити" : "Зберегти"}
        title={
          {
            create: "Створення одиниці виміру",
            edit: "Редагування одиниці виміру",
            view: "Інформація про одиницю виміру",
            delete: "Видалення одиниці виміру",
          }[modalMode]
        }
        description={
          {
            create: "Вкажіть деталі про одиницю виміру",
            edit: `Оновлення одиниці виміру "${initialMeasureData?.measureName}"`,
            view: `Огляд одиниці виміру "${measureData.measureName}"`,
            delete: `Ви дійсно бажаєте видалити одиницю виміру "${measureData.measureName}"?`,
          }[modalMode]
        }
        onSubmit={
          modalMode === "create"
            ? handleCreateMeasure
            : modalMode === "edit"
              ? () => handleEditMeasure(selectedMeasureId)
              : modalMode === "delete"
                ? () => handleDeleteMeasure(selectedMeasureId)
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

          setInitialMeasureData(null);
          setModalMode(null);
        }}
      >
        {(modalMode === "create" || modalMode === "edit") && (
          <MeasureForm
            measureData={measureData}
            setMeasureData={setMeasureData}
            isEdit={modalMode === "edit"}
            isCreate={modalMode === "create"}
          />
        )}

        {modalMode === "view" && <MeasureDetails measureData={measureData} />}

        {modalMode === "delete" && <p>Цю дію неможливо буде скасувати.</p>}
      </FormModal>

      <ConfirmModal
        isOpen={showConfirmModal}
        title="Скасування змін"
        description="Усі зміни, що були внесені до цієї форми не зберігаються. Чи бажаєте продовжити?"
        onSubmit={() => {
          setMeasureData(MeasureMapper.toFormData());
          setInitialMeasureData(null);
          setModalMode(null);
          setSelectedMeasureId(null);
          setShowConfirmModal(false);
        }}
        onClose={() => setShowConfirmModal(false)}
      ></ConfirmModal>
      <Header />
      <div className="p-12 flex flex-col flex-wrap gap-12">
        <div className="flex flex-row justify-between">
          <div className="flex flex-col">
            <h2 className="text-xl font-bold">Одиниці виміру</h2>
            <p>Облік одиниць виміру підприємства</p>
          </div>
          <div className="flex flex-row flex-wrap gap-4 items-center">
            <button
              type="button"
              onClick={handleOpenCreateModal}
              className="btn btn-primary"
            >
              Додати одиницю виміру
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
                type="search"
                onChange={(e) => {
                  setSearchValue(e.target.value);
                  setCurrentPage(1);
                }}
                required
                placeholder="Пошук"
              />
            </label>
          </div>
          <Table
            cols={cols}
            rows={currentRows}
            onDelete={handleOpenDeleteModal}
            onEdit={handleOpenEditModal}
            onView={handleOpenViewModal}
          ></Table>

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
              {filteredRows.length} одиниць
            </p>
          </div>
        </div>
      </div>
    </>
  );
}
