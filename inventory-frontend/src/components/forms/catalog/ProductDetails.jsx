/**
 * Відображення модального вікна деталей товарної одиниці
 * @param productData - дані товарної позиції
 */
export default function ProductDetails({ productData }) {
    const sections = [
        {
            title: "Основна інформація",
            items: [
                { label: "Артикул", value: productData.sku },
                { label: "Назва", value: productData.name },
                { label: "Опис", value: productData.description || "—" },
                { label: "Категорія", value: productData.categoryTitle|| "—" },
                { label: "Одиниця виміру", value: productData.unitMeasureName || "—" },
                { label: "Ціна за одиницю", value: productData.unitPrice != null ? `${productData.unitPrice}` : "—" },
                { label: "ABC-класифікація", value: productData.abcClassification || "—" },
            ],
        },
        {
            title: "Властивості товару",
            items: [
                { label: "Крихкий товар", value: productData.isFragile },
                { label: "Містить токсичні речовини", value: productData.containsToxicSubstance },
                { label: "Температурний режим", value: productData.isTemperatureSensitive },
                { label: "Контроль терміну придатності", value: productData.requiresExpiryControl },
            ],
        },
        {
            title: "Службова інформація",
            items: [
                { label: "Хто створив", value: productData.createdBy || "—" },
                { label: "Коли створено", value: productData.createdAt || "—" },
                { label: "Хто оновив", value: productData.updatedBy || "—" },
                { label: "Останнє оновлення", value: productData.updatedAt || "—" },
            ],
        },
    ];

    return (
        <div className="space-y-5">
            {sections.map((section) => (
                <section key={section.title} className="space-y-2">
                    <h4 className="text-sm font-semibold text-base-content/60">
                        {section.title}
                    </h4>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                        {section.items.map(({ label, value }) => (
                            <div
                                key={label}
                                className="rounded-lg bg-base-200/50 px-4 py-3"
                            >
                                <p className="text-xs text-base-content/50 mb-1">
                                    {label}
                                </p>

                                {typeof value === "boolean" ? (
                                    <span
                                        className={`badge ${
                                            value ? "badge-success badge-soft" : "badge-ghost"
                                        }`}
                                    >
                                        {value ? "Так" : "Ні"}
                                    </span>
                                ) : (
                                    <p className="text-sm font-medium wrap-break-words">
                                        {value ?? "—"}
                                    </p>
                                )}
                            </div>
                        ))}
                    </div>
                </section>
            ))}
        </div>
    );
}