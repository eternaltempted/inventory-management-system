
import { useEffect, useState } from "react";

import PageLayout from "../../components/ui/PageLayout";
import FormModal from "../../components/modals/FormModal";
import ConfirmModal from "../../components/modals/ConfirmModal";
import Notification from "../../components/ui/Notification";

import InboundReceiptService from "../../services/receipt/InboundReceiptService";
import CounterpartyService from "../../services/user/CounterpartyService";

import InboundReceiptMapper from "../../mappers/receipt/InboundReceiptMapper";
import useInboundReceiptEventHandler from "../../hooks/receipt/useInboundReceiptEventHandler";
import InboundReceiptForm from "../../components/forms/receipt/InboundReceiptForm";
import InboundReceiptItemForm from "../../components/forms/receipt/InboundReceiptItemForm";
import InboundReceiptItemMapper from "../../mappers/receipt/InboundReceiptItemMapper";

/**
 * Сторінка обліку надходжень до підприємства
 */
export default function InboundReceiptPage() {
  const cols = [
    "ID",
    "Назва накладної",
    "Статус",
    "Дата доставки",
    "Вартість без ПДВ",
    "Вартість з ПДВ",
  ];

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

  const [inboundReceiptData, setInboundReceiptData] = useState(
    InboundReceiptMapper.toFormData()
  );

  const [counterparties, setCounterparties] = useState([]);
  const [notification, setNotification] = useState(null);

    const [itemData, setItemData] = useState(
        InboundReceiptItemMapper.toFormData()
    );
  const [receiptItems, setReceiptItems] = useState([]);

  useEffect(() => {
    async function loadData() {
      try {
        const [receipts, counterpartiesData] = await Promise.all([
          InboundReceiptService.getReceipts(),
          CounterpartyService.getCounterparties(),
        ]);

        const sorted = [...receipts].sort((a, b) => b.id - a.id);

        setTableState((prev) => ({
          ...prev,
          rows: InboundReceiptMapper.toTableRows(sorted),
        }));

        setCounterparties(counterpartiesData);
      } catch (error) {
        setNotification({
          type: "error",
          message: "Не вдалося завантажити акти надходження товарних позицій.",
        });
      }
    }

    loadData();
  }, []);

  const {
    handleOpenCreateModal,
    handleSaveNewReceipt,
    handleOpenEditModal,
    handlePostReceipt,
    handleSaveReceiptChanges,
    handleOpenDeleteModal,
    handleOpenViewModal,
    handleDeleteReceipt,
    handleAddItem,
    handleOpenItemsModal
  } = useInboundReceiptEventHandler({
    inboundReceiptData,
    setInboundReceiptData,
    setRows: (rows) =>
      setTableState((prev) => ({
        ...prev,
        rows,
      })),
    setNotification,
    modalState,
    setModalState,
    setItemData,
    itemData,
    setReceiptItems
  });

  const isFormValid =
    (inboundReceiptData.title ?? "").trim() !== "" &&
    Boolean(inboundReceiptData.counterpartyId);

  const hasChanges =
    modalState.initialData !== null &&
    JSON.stringify(inboundReceiptData) !==
      JSON.stringify(modalState.initialData);

  const resetModal = () => {
    setModalState({
      mode: null,
      selectedId: null,
      initialData: null,
      showConfirm: false,
    });
  };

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
          message={notification.message}
          errors={notification.errors}
          onClose={() => setNotification(null)}
        />
      )}

      <FormModal
        isOpen={
            ["register", "edit", "view", "delete"]
                .includes(modalState.mode)
        }
        size="lg"
        title={{
          register: "Реєстрація документа надходження матеріалів до складу",
          edit: "Редагування документа надходження матеріалів до складу",
          delete: "Видалення документа надходження матеріалів до складу",
          view: "Документ надходження матеріалів до складу",
        }[modalState.mode]}
        description={{
          register: "Вкажіть дані для реєстрації надходження матеріалів до складу",
          edit: "Заповніть нові дані документа",
          view: `Перегляд документа надходження №${modalState.selectedId}`,
          delete: `Ви дійсно бажаєте видалити документ ${modalState.selectedId}?`,
        }[modalState.mode]}
        showSubmit={modalState.mode !== "view"}
        submitText={{
          register: "Створити чернетку",
          edit: "Зберегти",
          delete: "Видалити",
        }[modalState.mode]}
        isSubmitDisabled={
          modalState.mode !== "delete" &&
          modalState.mode !== "view" &&
          !isFormValid
        }
        onSubmit={{
          register: handleSaveNewReceipt,
          edit: () => handleSaveReceiptChanges(modalState.selectedId),
          delete: () => handleDeleteReceipt(modalState.selectedId),
        }[modalState.mode]}
        onClose={() => {
          if (
            modalState.mode === "view" ||
            modalState.mode === "delete"
          ) {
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
        {(modalState.mode === "register" ||
          modalState.mode === "edit") && (
          <InboundReceiptForm
            inboundReceiptData={inboundReceiptData}
            setInboundReceiptData={setInboundReceiptData}
            counterparties={counterparties}
            isEdit={modalState.mode === "edit"}
            isCreate={modalState.mode === "register"}
          />
        )}

        {modalState.mode === "view" && (
          <InboundReceiptForm
            inboundReceiptData={inboundReceiptData}
            counterparties={counterparties}
          />
        )}

        {modalState.mode === "delete" && (
          <p>Цю дію неможливо буде скасувати.</p>
        )}
      </FormModal>

    <FormModal
        isOpen={modalState.mode === "items"}
        size="full"
        title={`Товари прибуткової накладної №${modalState.selectedId}`}
        description="Додайте товарні позиції до накладної."
        showSubmit={true}
        isSubmitDisabled={false}
        submitText="Додати товар"
        onSubmit={() => {
            handleAddItem();
        }}
        onClose={resetModal}
        >
        <div className="min-w-0 flex flex-col gap-4">
            <InboundReceiptItemForm
                itemData={itemData}
                setItemData={setItemData}
                receiptItems={receiptItems}
            />
        </div>
        </FormModal>

      <ConfirmModal
        isOpen={modalState.showConfirm}
        title="Скасування змін"
        description="Усі зміни, внесені до цієї форми, буде втрачено. Чи бажаєте продовжити?"
        onConfirm={() => {
          setInboundReceiptData(InboundReceiptMapper.toFormData());
          resetModal();
        }}
        onCancel={() =>
          setModalState((prev) => ({
            ...prev,
            showConfirm: false,
          }))
        }
      />

    <ConfirmModal
        isOpen={modalState.mode === "post"}
        title="Проведення накладної"
        description="Ви впевнені, що хочете провести прибуткову накладну? Це безпосередньо вплине на створення інвентаризаційних записів."
        onConfirm={async () => {
            await handlePostReceipt(modalState.selectedId);
            resetModal();
        }}
        onCancel={() => resetModal()}
    />

      <PageLayout
        title="Надходження"
        description="Облік прибуткових накладних до складу"
        buttons={{
          create: "Зареєструвати надходження",
        }}
        onAction={{
          create: handleOpenCreateModal,
          view: handleOpenViewModal,
          edit: handleOpenEditModal,
          delete: handleOpenDeleteModal,
          post: (receiptId) => {
            setModalState({
                mode: "post",
                selectedId: receiptId,
                initialData: null,
                showConfirm: false,
            });
        },
          registerItem: handleOpenItemsModal
        }}
        displayButtons={{
            edit: true,
            delete: true,
            post: true,
            registerItem: true
        }}
        tableState={tableState}
        setTableState={setTableState}
        cols={cols}
        rows={currentRows}
      >
      </PageLayout>
    </>
  );
}
