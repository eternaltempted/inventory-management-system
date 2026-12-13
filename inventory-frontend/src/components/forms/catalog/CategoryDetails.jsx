/**
 * Відображення модального вікна деталей категорії товару
 * @param categoryData - дані категорії товару
 */
export default function CategoryDetails({ categoryData }) {
    const sections = [
        {
            title: "Основна інформація",
            items: [
                { label: "Назва категорії", value: categoryData.categoryTitle },
                { label: "Ідентифікатор", value: categoryData.id },
                { label: "Хто створив", value: categoryData.createdBy },
                { label: "Коли створив", value: categoryData.createdAt },
            ],
        },
    ];

    return (
        <div className="space-y-4">
            {sections.map((section) => (
                <section key={section.title} className="space-y-3">
                    <h3 className="text-sm font-semibold text-base-content/60">
                        {section.title}
                    </h3>

                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-3">
                        {section.items.map(({ label, value }) => (
                            <div
                                key={label}
                                className="rounded-lg bg-base-200/50 px-3 py-2"
                            >
                                <p className="text-xs text-base-content/50 mb-1">
                                    {label}
                                </p>

                                <p className="text-sm font-medium wrap-break-word">
                                    {value ?? "—"}
                                </p>
                            </div>
                        ))}
                    </div>
                </section>
            ))}
        </div>
    );
}