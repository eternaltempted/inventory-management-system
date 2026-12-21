import { useEffect, useState } from "react";
import CounterpartyService from "../../services/user/CounterpartyService";
import Notification from "../../components/ui/Notification";
import FormModal from "../../components/modals/FormModal";
import CounterpartyMapper from "../../mappers/user/CounterpartyMapper";
import CounterpartyForm from "../../components/forms/user/CounterpartyForm";
import useCounterpartyEventHandler from "../../hooks/catalog/useCounterpartyEventHandler";
import ConfirmModal from "../../components/modals/ConfirmModal";
import PageLayout from "../../components/ui/PageLayout";

/**
 * Сторінка обліку контрагентів підприємства
 */
export default function CounterpartyPage() {
  const cols = [
    "Ідентифікатор",
    "Ім'я",
    "Прізвище",
    "Компанія",
    "Ел. пошта",
    "Номер телефону",
    "Місто",
    "Область",
    "Район",
    "Поштовий індекс",
    "Адреса",
  ];

  const [tableState, setTableState] = useState({
    rows: [],
    search: "",
    currentPage: 1,
    itemsPerPage: 5,
  });

  const [modalState, setModalState] = useState({
    mode: null,
    selectedId: null,
    initialData: null,
    showConfirm: null,
  });

  const [notification, setNotification] = useState(null);

  const [counterpartyData, setCounterpartyData] = useState(
    CounterpartyMapper.toFormData(),
  );

  const {
    handleCreateCounterparty,
    handleDeleteCounterparty,
    handleEditCounterparty,
    handleOpenCreateModal,
    handleOpenDeleteModal,
    handleOpenEditModal,
  } = useCounterpartyEventHandler({
    counterpartyData,
    setCounterpartyData,
    setTableState,
    setNotification,
    modalState,
    setModalState,
  });

  useEffect(() => {
    async function fetchCounterparties() {
      try {
        const counterparties = await CounterpartyService.getCounterparties();

        setTableState((prev) => ({
          ...prev,
          rows: CounterpartyMapper.toTableRows(counterparties),
        }));
      } catch (error) {
        console.log(error);
        setNotification({
          type: "error",
          message: "Не вдалося завантажити список контрагентів.",
        });
      }
    }

    fetchCounterparties();
  }, []);

  const evictModalState = () => {
    setModalState({
      mode: null,
      selectedId: null,
      initialData: null,
      showConfirm: false,
    });
  };
  

  const isFormValid = () => {
    const hasContactData =
      (counterpartyData.emailAddress ?? "").trim() !== "" &&
      (counterpartyData.phoneNumber ?? "").trim() !== "" &&
      (counterpartyData.city ?? "").trim() !== "" &&
      (counterpartyData.region ?? "").trim() !== "" &&
      (counterpartyData.district ?? "").trim() !== "" &&
      (counterpartyData.streetAddress ?? "").trim() !== "";

    const hasCompany = (counterpartyData.companyName ?? "").trim() !== "";

    const hasFirstName = (counterpartyData.firstName ?? "").trim() !== "";

    const hasSurname = (counterpartyData.surname ?? "").trim() !== "";

    const isCompany = hasCompany && !hasFirstName && !hasSurname;
    const isPerson = !hasCompany && hasFirstName && hasSurname;

    return hasContactData && (isCompany || isPerson);
  };

  const hasChanges =
    modalState.initialData !== null &&
    JSON.stringify(counterpartyData) !== JSON.stringify(modalState.initialData);

    const filteredRows = tableState.rows.filter((row) =>
    row.some((cell) =>
        String(cell ?? "")
        .toLowerCase()
        .includes(tableState.search.toLowerCase())
    )
    );

    const startIndex =
    (tableState.currentPage - 1) * tableState.itemsPerPage;

    const currentRows = filteredRows.slice(
    startIndex,
    startIndex + tableState.itemsPerPage
    );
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
            create: "Створення контрагента",
            edit: "Редагування контрагента",
            delete: "Видалення контрагента",
          }[modalState.mode]
        }
        description={
          {
            create: "Вкажіть деталі про контрагента",
            edit: `Оновлення контрагента "${
              modalState.initialData?.firstName
                ? modalState.initialData?.firstName
                : modalState.initialData?.companyName
            }"`,
            delete: `Ви дійсно бажаєте видалити контрагента?`,
          }[modalState.mode]
        }
        onSubmit={
          {
            create: handleCreateCounterparty,
            edit: () => handleEditCounterparty(modalState.selectedId),
            delete: () => {
              handleDeleteCounterparty(modalState.selectedId);
              setModalState((prev) => ({
                ...prev,
                mode: null,
              }));
            },
          }[modalState.mode]
        }
        onClose={
          {
            create: () => {
              if (hasChanges) {
                setModalState((prev) => ({
                  ...prev,
                  showConfirm: true,
                }));
              } else {
                setModalState((prev) => ({
                  ...prev,
                  mode: null,
                }));
              }
            },
            edit: () => {
              if (hasChanges) {
                setModalState((prev) => ({
                  ...prev,
                  showConfirm: true,
                }));
              } else {
                setModalState((prev) => ({
                  ...prev,
                  mode: null,
                }));
              }
            },
            delete: () => {
              setModalState((prev) => ({
                ...prev,
                mode: null,
              }));
            },
          }[modalState.mode]
        }
        isSubmitDisabled={modalState.mode !== "delete" && !isFormValid()}
        submitText={modalState.mode === "delete" ? "Видалити" : "Зберегти"}
      >
        {(modalState.mode === "create" || modalState.mode === "edit") && (
          <CounterpartyForm
            counterpartyData={counterpartyData}
            setCounterpartyData={setCounterpartyData}
          />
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
          setCounterpartyData(CounterpartyMapper.toFormData());
          evictModalState();
        }}
        onCancel={() =>
          setModalState((prev) => ({
            ...prev,
            showConfirm: false,
          }))
        }
      />

      <PageLayout
        title={"Контрагенти"}
        description={"Облік контрагентів підприємства"}
        buttons={{
            create: "Створити контрагента"
        }}
        onAction={{
            create: handleOpenCreateModal,
            edit: handleOpenEditModal,
            delete: handleOpenDeleteModal
        }}
        displayButtons={{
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
