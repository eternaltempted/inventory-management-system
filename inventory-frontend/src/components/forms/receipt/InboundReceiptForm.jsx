import CounterpartySelect from "../../selectors/CounterpartySelect";

/**
 * Форма для створення прибуткової накладної
 * @param inboundReceiptData - дані прибуткової накладної з форми
 * @param setInboundReceiptData - функція встановлення даних прибуткової накладної 
 * @param isEdit - встановлює значення для відображення модального вікна з формою для редагування
 * @param isCreate - встановлює значення для відображення модального вікна з формою для створення
 */
export default function InboundReceiptForm({
    inboundReceiptData,
    setInboundReceiptData,
    isEdit = false,
    isCreate = false
}) {

    const updateField = (field, value) => {
        setInboundReceiptData(prev => ({
            ...prev,
            [field]: value
        }));
    };

    const isCompleted = inboundReceiptData.currentStatus === "COMPLETED";

    return <>

        {(isEdit || isCreate) && (
            <div>
                <h2 className="font-semibold mb-3">
                    Загальна інформація
                </h2>
                <div className="flex flex-col gap-6">
                <section>
                    <div className="grid grid-cols-1 gap-4">
                        <div className="grid grid-cols-2 gap-4">
                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">Назва документа</legend>
                                <input
                                className="input input-bordered w-full"
                                value={inboundReceiptData.title}
                                placeholder="Назва"
                                onChange={e => updateField("title", e.target.value)}
                                disabled={isCompleted}
                                />
                            </fieldset>

                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">
                                    Дата доставки
                                </legend>

                                <input
                                    type="datetime-local"
                                    className="input input-bordered w-full"
                                    value={inboundReceiptData?.deliveredAt?.slice(0, 16) ?? ""}
                                    onChange={e => updateField("deliveredAt", e.target.value)}
                                    disabled={isCompleted}
                                />
                            </fieldset>
                        </div>

                        <div className="flex flex-col">
                        <h2 className="font-semibold mb-1">
                             Інформація про контрагента
                        </h2>
                        <p className="text-gray-400 text-sm">Виберіть контрагента зі списку</p>
                        </div>
                        <div className="flex flex-col gap-4">
                            <CounterpartySelect
                                onChange={id => updateField("counterpartyId", id)}
                                value={inboundReceiptData.counterpartyId}
                                isCompleted={isCompleted}
                            />
                        </div>

                    </div>
                </section>
            </div>  
            </div>

        )}
    </>
}