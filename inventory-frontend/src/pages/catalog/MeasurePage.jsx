
import { useEffect, useState } from "react";

import ProductService from "../../services/catalog/ProductService";
import MeasureMapper from "../../mappers/catalog/MeasureMapper";

import useMeasureEventHandler from "../../hooks/catalog/useMeasureEventHandler";

import Notification from "../../components/ui/Notification";
import FormModal from "../../components/modals/FormModal";
import ConfirmModal from "../../components/modals/ConfirmModal";
import MeasureForm from "../../components/forms/catalog/MeasureForm";
import MeasureDetails from "../../components/forms/catalog/MeasureDetails";
import PageLayout from "../../components/ui/PageLayout";

/**
 * Сторінка обліку одиниць виміру підприємства
 */
export default function MeasurePage() {
  const cols = [
    "Ідентифікатор",
    "Назва одиниці",
    "Символ одиниці",
  ];

  const [tableState, setTableState] = useState({
    rows: [],
    search: "",
    currentPage: 1,
    itemsPerPage: 10,
  });

  const [measureData, setMeasureData] = useState(
    MeasureMapper.toFormData()
  );

  const [modalMode, setModalMode] = useState(null);
  const [showConfirmModal, setShowConfirmModal] = useState(false);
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
    setRows: (rows) =>
      setTableState((prev) => ({
        ...prev,
        rows,
      })),
    setNotification,
    setModalMode,
    setInitialMeasureData,
    setSelectedMeasureId,
  });

  useEffect(() => {
    async function loadMeasures() {
      try {
        const measures = await ProductService.getUnitMeasures();
        const sorted = [...measures].sort((a, b) => a.id - b.id);

        setTableState((prev) => ({
          ...prev,
          rows: MeasureMapper.toTableRows(sorted),
        }));
      } catch (error) {
        setNotification({
          type: "error",
          message: error.message,
          errors: error.errors,
        });
      }
    }

    loadMeasures();
  }, []);

  const isFormValid =
    (measureData.measureName ?? "").trim() !== "" &&
    (measureData.measureSymbol ?? "").trim() !== "";

  const hasChanges =
    initialMeasureData !== null &&
    JSON.stringify(measureData) !==
      JSON.stringify(initialMeasureData);

  const filteredRows = tableState.rows.filter((row) =>
    row.some((cell) =>
      String(cell ?? "")
        .toLowerCase()
        .includes(tableState.search.toLowerCase())
    )
  );

  const currentRows = filteredRows.slice(
    (tableState.currentPage - 1) * tableState.itemsPerPage,
    tableState.currentPage * tableState.itemsPerPage
  );

  const resetModal = () => {
    setMeasureData(MeasureMapper.toFormData());
    setInitialMeasureData(null);
    setSelectedMeasureId(null);
    setModalMode(null);
    setShowConfirmModal(false);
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
          modalMode !== "delete" &&
          modalMode !== "view" &&
          !isFormValid
        }
        showSubmit={modalMode !== "view"}
        submitText={modalMode === "delete" ? "Видалити" : "Зберегти"}
        title={{
          create: "Створення одиниці виміру",
          edit: "Редагування одиниці виміру",
          view: "Інформація про одиницю виміру",
          delete: "Видалення одиниці виміру",
        }[modalMode]}
        description={{
          create: "Вкажіть деталі про одиницю виміру",
          edit: `Оновлення одиниці виміру "${initialMeasureData?.measureName}"`,
          view: `Огляд одиниці виміру "${measureData.measureName}"`,
          delete: `Ви дійсно бажаєте видалити одиницю виміру "${measureData.measureName}"?`,
        }[modalMode]}
        onSubmit={{
          create: handleCreateMeasure,
          edit: () => handleEditMeasure(selectedMeasureId),
          delete: () => handleDeleteMeasure(selectedMeasureId),
        }[modalMode]}
        onClose={() => {
          if (modalMode === "view" || modalMode === "delete") {
            resetModal();
            return;
          }

          if (hasChanges) {
            setShowConfirmModal(true);
          } else {
            resetModal();
          }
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

        {modalMode === "view" && (
          <MeasureDetails measureData={measureData} />
        )}

        {modalMode === "delete" && (
          <p>Цю дію неможливо буде скасувати.</p>
        )}
      </FormModal>

      <ConfirmModal
        isOpen={showConfirmModal}
        title="Скасування змін"
        description="Усі зміни, внесені до цієї форми, буде втрачено. Чи бажаєте продовжити?"
        onConfirm={resetModal}
        onCancel={() => setShowConfirmModal(false)}
      />

      <PageLayout
        title="Одиниці виміру"
        description="Облік одиниць виміру товарів підприємства"
        buttons={{
          create: "Створити одиницю виміру",
        }}
        onAction={{
          create: handleOpenCreateModal,
          view: handleOpenViewModal,
          edit: handleOpenEditModal,
          delete: handleOpenDeleteModal,
        }}
        displayButtons={{
          view: true,
          edit: true,
          delete: true,
        }}
        tableState={tableState}
        setTableState={setTableState}
        cols={cols}
        rows={currentRows}
      />
    </>
  );
}
