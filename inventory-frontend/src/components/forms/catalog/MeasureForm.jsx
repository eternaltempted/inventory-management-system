
/**
 * Форма для заповнення інформації про одиницю виміру
 * @param measureData - дані одиниці виміру з форми
 * @param setMeasureData - функція встановлення даних одиниці виміру
 * @param isEdit - встановлює значення для відображення модального вікна з формою для редагування
 * @param isCreate - встановлює значення для відображення модального вікна з формою для створення
 */
export default function MeasureForm({
    measureData,
    setMeasureData,
    isEdit = false,
    isCreate = false,
}) {
    const updateField = (field, value) => {
        setMeasureData(prev => ({
            ...prev,
            [field]: value
        }));
    };

    return (
        <>
            {(isEdit || isCreate) && (
            <div className="flex flex-col gap-6">
                <section>
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Назва одиниці виміру</legend>
                        <input
                        className="input input-bordered w-full"
                        required
                        value={measureData.measureName}
                        onChange={e => updateField("measureName", e.target.value)}
                        maxLength={10}
                        />
                    </fieldset>
                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Символ одиниці виміру</legend>
                        <input
                        className="input input-bordered w-full"
                        required
                        value={measureData.measureSymbol}
                        onChange={e => updateField("measureSymbol", e.target.value)}
                        maxLength={10}
                        />
                    </fieldset>
                    </div>
                </section>
            </div>     
            )}
        </>
    )
}