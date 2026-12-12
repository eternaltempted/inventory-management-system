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
                    <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
                    <fieldset className="fieldset">
                        <legend className="fieldset-legend">Категорія товару</legend>
                        <input
                        className="input input-bordered w-full"
                        value={categoryData.title}
                        onChange={e => updateField("title", e.target.value)}
                        />
                    </fieldset>
                    </div>
                </section>
            </div>     
            )}
        </>
    )
}