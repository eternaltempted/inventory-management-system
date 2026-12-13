/**
 * Форма для створення прибуткової накладної
 * @param inboundReceiptData - дані прибуткової накладної з форми
 * @param setInboundReceiptData - функція встановлення даних прибуткової накладної 
 * @param counterparties - масив контрагентів підприємства
 * @param isEdit - встановлює значення для відображення модального вікна з формою для редагування
 * @param isCreate - встановлює значення для відображення модального вікна з формою для створення
 */
export default function InboundReceiptForm({
    inboundReceiptData,
    setInboundReceiptData,
    counterparties = [],
    isEdit = false,
    isCreate = false,
}) {
    const updateField = (field, value) => {
        setInboundReceiptData(prev => ({
            ...prev,
            [field]: value
        }));
    };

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
                                />
                            </fieldset>

                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">
                                    Дата доставки
                                </legend>

                                <input
                                    type="datetime-local"
                                    className="input input-bordered w-full"
                                    value={inboundReceiptData.deliveredAt}
                                    onChange={e => updateField("deliveredAt", e.target.value)}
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
                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">Контрагент</legend>

                                <select
                                    className="select select-bordered w-full"
                                    value={inboundReceiptData.counterpartyId ?? ""}
                                    onChange={e => updateField("counterpartyId", Number(e.target.value))}
                                >
                                    <option value="" disabled>
                                        Оберіть контрагента
                                    </option>

                                    {counterparties.map(counterparty => (
                                        <option key={counterparty.id} value={counterparty.id}>
                                            {counterparty.companyName
                                                ? counterparty.companyName
                                                : `${counterparty.firstName} ${counterparty.surname}`
                                            }
                                        </option>
                                    ))}
                                </select>
                            </fieldset>
                        </div>

                    </div>
                </section>
            </div>  
            </div>

        )}
    </>
}