
/**
 * Форма для створення видаткової накладної
 * @param outboundReceiptData - дані видаткової накладної з форми
 * @param setOutboundReceiptData - функція встановлення даних видаткової накладної 
 * @param couriers - масив кур'єрів підприємства
 * @param counterparties - масив контрагентів підприємства
 * @param isEdit - встановлює значення для відображення модального вікна з формою для редагування
 * @param isCreate - встановлює значення для відображення модального вікна з формою для створення
 * @param isAssign - встановлює значення для відображення модального вікна з формою для призначення кур'єра
 */
export default function OutboundReceiptForm({
    outboundReceiptData,
    setOutboundReceiptData,
    couriers = [],
    counterparties = [],
    isEdit = false,
    isCreate = false,
    isAssign = false,
}) {
    const updateField = (field, value) => {
        setOutboundReceiptData(prev => ({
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
                    <div className="flex flex-col gap-4">
                        <div className="grid grid-cols-2 gap-4">
                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">Назва документа</legend>
                                <input
                                className="input input-bordered w-full"
                                value={outboundReceiptData.title}
                                placeholder="Назва"
                                onChange={e => updateField("title", e.target.value)}
                                required
                                maxLength={60}
                                />
                            </fieldset>

                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">Контрагент</legend>

                                <select
                                    className="select select-bordered w-full"
                                    value={outboundReceiptData.counterpartyId ?? ""}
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

                                <p className="label">Виберіть контрагента зі списку</p>
                            </fieldset>
                        </div>
                        </div>

                </section>
            </div>  
            </div>

        )}

        {(isAssign) && (
            <div>
                <div className="flex flex-col gap-6">
                <section>
                    <div className="flex flex-col gap-4">
                        <div className="grid gap-4">
                            <fieldset className="fieldset">
                                <legend className="fieldset-legend">Кур'єр</legend>

                                <select
                                    className="select select-bordered w-full"
                                    value={outboundReceiptData.courierId ?? ""}
                                    onChange={e => updateField("courierId", Number(e.target.value))}
                                >
                                    <option value="" disabled>
                                        Оберіть кур'єра
                                    </option>

                                    {couriers.map(courier => (
                                        <option key={courier.id} value={courier.id}>
                                            {`${courier.firstName} ${courier.surname}`}
                                        </option>
                                    ))}
                                </select>

                                <p className="label">Виберіть кур'єра зі списку</p>
                            </fieldset>
                        </div>
                        </div>

                </section>
            </div>  
            </div>
        )}
    </>
}