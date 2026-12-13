/**
 * Форма для створення товарної позиції
 * @param productData - дані товарної позиції з форми
 * @param setProductData - функція встановлення даних товарної позиції
 * @param categories - масив категорій товарних позицій
 * @param measures - масив одиниць виміру товарних позицій
 * @param isEdit - встановлює значення для відображення модального вікна з формою для редагування
 * @param isCreate - встановлює значення для відображення модального вікна з формою для створення
 */
export default function ProductForm({
    productData,
    setProductData,
    categories = [],
    measures = [],
    isEdit = false,
    isCreate = false
}) {

    const updateField = (field, value) => {
        setProductData(prev => ({
            ...prev,
            [field]: value
        }));
    };

    return (
        <>
            {(isEdit || isCreate) && (
            <div className="flex flex-col gap-6">
                <section>
                    <h2 className="font-semibold mb-3">
                    Основна інформація
                    </h2>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">SKU</legend>
                        <input
                        className="input input-bordered w-full"
                        value={productData.sku}
                        disabled={isEdit}
                        onChange={e => updateField("sku", e.target.value)}
                        required={!isEdit}
                        maxLength={10}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Назва товару</legend>
                        <input
                        className="input input-bordered w-full"
                        value={productData.name}
                        onChange={e => updateField("name", e.target.value)}
                        required
                        maxLength={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Опис товару</legend>
                        <textarea
                        className="textarea textarea-bordered w-full resize-none"
                        value={productData.description ?? ""}
                        onChange={e => updateField("description", e.target.value)}
                        maxLength={60}
                        />
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Категорія</legend>
                        <select
                        className="select select-bordered w-full"
                        value={productData.categoryId}
                        onChange={e => updateField("categoryId", e.target.value)}
                        required
                        >
                        <option value="" disabled>Оберіть категорію</option>
                        {categories.map(category => (
                            <option key={category.id} value={category.id}>
                            {category.title}
                            </option>
                        ))}
                        </select>
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Одиниця виміру</legend>
                        <select
                        className="select select-bordered w-full"
                        value={productData.unitMeasureId}
                        onChange={e => updateField("unitMeasureId", Number(e.target.value))}
                        required
                        >
                        <option value="" disabled>Оберіть одиницю виміру</option>
                        {measures.map(measure => (
                            <option key={measure.id} value={measure.id}>
                            {measure.measureName} ({measure.measureSymbol})
                            </option>
                        ))}
                        </select>
                    </fieldset>

                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Ціна за одиницю</legend>
                        <input
                        type="number"
                        min="0"
                        step="0.01"
                        className="input input-bordered w-full"
                        value={productData.unitPrice}
                        onChange={e => updateField("unitPrice", e.target.value)}
                        required
                        />
                    </fieldset>
                    </div>
                </section>

                <div className="divider my-0" />

                <section>
                    <h2 className="font-semibold mb-3">Умови зберігання</h2>

                    <div className="flex flex-wrap gap-4">
                    {[
                        ["isFragile", "Крихкий продукт"],
                        ["isTemperatureSensitive", "Чутливість до температур"],
                        ["containsToxicSubstance", "Вміст небезпечних речовин"],
                        ["requiresExpiryControl", "Контроль терміну придатності"],
                    ].map(([field, label]) => (
                        <label key={field} className="flex items-center text-[14px] gap-2">
                        <input
                            type="checkbox"
                            className="checkbox checkbox-xs"
                            checked={productData[field]}
                            onChange={e => updateField(field, e.target.checked)}
                        />
                        {label}
                        </label>
                    ))}
                    </div>
                </section>
            </div>
            )}
        </>
    );
}