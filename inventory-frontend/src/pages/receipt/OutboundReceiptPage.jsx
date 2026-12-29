
import { useEffect, useState } from "react";

import PageLayout from "../../components/ui/PageLayout";
import FormModal from "../../components/modals/FormModal";
import ConfirmModal from "../../components/modals/ConfirmModal";
import Notification from "../../components/ui/Notification";

import OutboundReceiptMapper from "../../mappers/receipt/OutboundReceiptMapper";
import useOutboundReceiptEventHandler from "../../hooks/receipt/useOutboundReceiptEventHandler";
import OutboundReceiptItemForm from "../../components/forms/receipt/OutboundReceiptItemForm";
import OutboundReceiptForm from "../../components/forms/receipt/OutboundReceiptForm";
import OutboundReceiptItemMapper from "../../mappers/receipt/OutboundReceiptItemMapper";
import OutboundReceiptService from "../../services/receipt/OutboundReceiptService";

/**
 * Сторінка обліку відвантажень від підприємства
 */
export default function OutboundReceiptPage() {
  const cols = [
    "ID",
    "Назва накладної",
    "Статус",
    "Дата доставки",
    "Статус доставки",
    "Причина скасування",
    "Вартість без ПДВ",
    "Вартість з ПДВ",
  ];

  const [tableState, setTableState] = useState({
    rows: [],
    search: "",
    currentPage: 0,
    itemsPerPage: 10,
    totalPages: 0,
    totalElements: 0,
  });

  const [modalState, setModalState] = useState({
    mode: null,
    selectedId: null,
    initialData: null,
    showConfirm: false,
  });

  const [outboundReceiptData, setOutboundReceiptData] = useState(
    OutboundReceiptMapper.toFormData()
  );

  const [notification, setNotification] = useState(null);
  const [loading, setLoading] = useState(false);

    const [itemData, setItemData] = useState(
        OutboundReceiptItemMapper.toFormData()
    );
  const [receiptItems, setReceiptItems] = useState([]);

  useEffect(() => {
    async function loadReceipts() {
      try {
        
        setLoading(true);
        
        const request = await OutboundReceiptService.getReceipts(
          tableState.currentPage,
          tableState.itemsPerPage,
          tableState.search
        );

        setTableState((prev) => ({
          ...prev,
          rows: OutboundReceiptMapper.toTableRows(request.content),
          totalPages: request.page.totalPages,
          totalElements: request.page.totalElements
        }));
      } catch {
        setNotification({
          type: "error",
          message: "Не вдалося завантажити акти відвантаження."
        })
      } finally {
        setLoading(false);
      }
    }

    loadReceipts();
  }, [
    tableState.currentPage,
    tableState.itemsPerPage,
    tableState.search
  ])

  const {
    handleAddItem,
    handleDeleteReceipt,
    handleOpenCreateModal,
    handleOpenDeleteModal,
    handleAssignCourier,
    handleOpenCourierModal,
    handleOpenEditModal,
    handleOpenItemsModal,
    handleOpenViewModal,
    handlePostReceipt,
    handleSaveNewReceipt,
    handleSaveReceiptChanges
  } = useOutboundReceiptEventHandler({
    outboundReceiptData,
    setOutboundReceiptData,
    tableState,
    setTableState,
    setNotification,
    modalState,
    setModalState,
    itemData,
    setItemData,
    setReceiptItems
  })

  const isFormValid =
    (outboundReceiptData.title ?? "").trim() !== "" &&
    Boolean(outboundReceiptData.counterpartyId);

  const hasChanges =
    modalState.initialData !== null &&
    JSON.stringify(outboundReceiptData) !==
      JSON.stringify(modalState.initialData);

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
          message={notification.message}
          errors={notification.errors}
          onClose={() => setNotification(null)}
        />
      )}

      <FormModal
        isOpen={
            ["register", "edit", "view", "delete", "assign"]
                .includes(modalState.mode)
        }
        size="lg"
        title={{
          register: "Реєстрація документа відвантаження матеріалів зі складу",
          edit: "Редагування документа відвантаження матеріалів зі складу",
          assign: "Призначення водія для доставки товарів за накладною",
          delete: "Видалення документа відвантаження матеріалів зі складу",
        }[modalState.mode]}
        description={{
          register: "Вкажіть дані для реєстрації відвантаження матеріалів зі складу",
          edit: "Заповніть нові дані документа",
          assign: "Оберіть водія для доставки товарів за накладною",
          delete: `Ви дійсно бажаєте видалити документ №${modalState.selectedId}?`,
        }[modalState.mode]}
        showSubmit={modalState.mode !== "view"}
        submitText={{
          register: "Створити чернетку",
          assign: "Призначити",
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
          assign: () => handleAssignCourier(modalState.selectedId, outboundReceiptData.courierId)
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
          <OutboundReceiptForm
            outboundReceiptData={outboundReceiptData}
            setOutboundReceiptData={setOutboundReceiptData}
            isEdit={modalState.mode === "edit"}
            isCreate={modalState.mode === "register"}
          />
        )}

        {(modalState.mode === "assign") && (
            <OutboundReceiptForm
                outboundReceiptData={outboundReceiptData}
                setOutboundReceiptData={setOutboundReceiptData}
                isAssign={true}
            />
        )}

        {modalState.mode === "view" && (
          <OutboundReceiptForm
            outboundReceiptData={outboundReceiptData}
          />
        )}

        {modalState.mode === "delete" && (
          <p>Цю дію неможливо буде скасувати.</p>
        )}
      </FormModal>

    <FormModal
        isOpen={modalState.mode === "items"}
        size="full"
        title={`Товари видаткової накладної №${modalState.selectedId}`}
        description="Додайте товарні позиції до накладної."
        showSubmit={true}
        isSubmitDisabled={
            !itemData.batchId ||
            !itemData.qty ||
            !itemData.vatPercentage
        }
        submitText="Додати товар"
        onSubmit={() => {
            handleAddItem();
        }}
        onClose={resetModal}
        >
        <div className="min-w-0 flex flex-col gap-4">
            <OutboundReceiptItemForm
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
          setOutboundReceiptData(OutboundReceiptMapper.toFormData());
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
        description="Ви впевнені, що хочете провести видаткову накладну? 
        Це безпосередньо вплине на зміну існуючих інвентаризаційних записів."
        onConfirm={async () => {
            await handlePostReceipt(modalState.selectedId);
            resetModal();
        }}
        onCancel={() => resetModal()}
    />

      <PageLayout
        title="Відвантаження"
        description="Облік видаткових накладних до складу"
        buttons={{
          create: "Зареєструвати відвантаження",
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
        assign: handleOpenCourierModal,
        registerItem: handleOpenItemsModal
        }}
        displayButtons={{
            edit: true,
            delete: true,
            post: true,
            registerItem: true,
            assign: false, // todo: assign feature with couriers
        }}
        tableState={tableState}
        setTableState={setTableState}
        cols={cols}
        rows={tableState.rows}
        loading={loading}
      >
      </PageLayout>
    </>
  );
}
