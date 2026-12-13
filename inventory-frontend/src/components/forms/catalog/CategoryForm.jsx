/**
 * Форма для керування існуючою категорією товару
 * @param categoryData дані категорії (назва)
 * @param setCategoryData значення, на яке необхідно встановити дані категорії
 * @param isEdit чи редагується ця категорія наразі (за замовчуванням - ```false```)
 * @param isCreate чи створюється ця категорія наразі (за замовчуванням - ```false```)
 */
export default function CategoryForm({
    categoryData,
    setCategoryData,
    isEdit = false,
    isCreate = false,
}) {
    const updateField = (field, value) => {
        setCategoryData(prev => ({
            ...prev,
            [field]: value
        }));
    };

    return (
        <>
            {(isEdit || isCreate) && (
            <div className="flex flex-col gap-6">
                <section>
                    <div className="grid grid-cols-1 gap-4">
                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Категорія товару</legend>
                        <input
                        className="input input-bordered w-full"
                        value={categoryData.title}
                        required
                        onChange={e => updateField("title", e.target.value)}
                        maxLength={30}
                        />
                        
                    </fieldset>
                    </div>
                </section>
            </div>     
            )}
        </>
    )
}