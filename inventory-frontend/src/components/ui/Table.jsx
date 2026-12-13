import {
    IconPencil,
    IconTrash,
    IconEye,
    IconSearch,
    IconPackageExport,
    IconTagPlus
} from "@tabler/icons-react";

export default function Table({
    cols = [],
    rows = [],
    onView,
    onEdit,
    onDelete,
    onPost,
    onItemAdd,
    showButtons = {}
}) {

    return (<>
    <table className="table">
            <thead>
                <tr>
                    {cols.map((col, index) => (
                        <th key={index}>{col}</th>
                    ))}
                    {Object.values(showButtons).some(Boolean) && (
                        <th className="text-right">Дії</th>
                    )}
                </tr>
            </thead>

            <tbody>
                {rows.length === 0 ? (
                    <tr>
                        <td
                            colSpan={cols.length + 1}
                            className="h-20 p-0"
                        >
                            <div className="flex h-40 flex-col items-center justify-center gap-2 text-base-content/50">
                                <IconSearch
                                    size={28}
                                    stroke={1.5}
                                    className="opacity-50"
                                />

                                <span className="font-medium">
                                    Результатів не знайдено
                                </span>
                            </div>
                        </td>
                    </tr>
                ) : (
                    rows.map((row, rowIndex) => (
                        <tr key={rowIndex}>
                            {row.map((cell, cellIndex) => (
                                <td key={cellIndex}>
                                    {cell ?? "—"}
                                </td>
                            ))}

                            <td>
                                <div className="flex justify-end gap-0.5">

                                    {showButtons.post && (
                                        <button
                                            type="button"
                                            className="btn btn-ghost text-[#4b9a49] btn-sm px-1"
                                            title="Провести"
                                            onClick={() => onPost?.(row[0])}
                                        >
                                            <IconPackageExport size={18} stroke={1.8} />
                                        </button>
                                    )}

                                    {showButtons.registerItem && (
                                        <button
                                            type="button"
                                            className="btn btn-ghost text-[#316ebe] btn-sm px-1"
                                            title="Зареєструвати товари"
                                            onClick={() => onItemAdd?.(row[0])}
                                        >
                                            <IconTagPlus size={18} stroke={1.8} />
                                        </button>
                                    )}
                                    
                                    {showButtons.view && (
                                    <button
                                        type="button"
                                        className="btn btn-ghost btn-sm px-1"
                                        title="Переглянути"
                                        onClick={() => onView?.(row[0])}
                                    >
                                        <IconEye size={18} stroke={1.8} />
                                    </button>
                                    )}

                                    {showButtons.edit && (
                                    <button
                                        type="button"
                                        className="btn btn-ghost btn-sm px-1"
                                        title="Редагувати"
                                        onClick={() => onEdit?.(row[0])}
                                    >
                                        <IconPencil size={18} stroke={1.8} />
                                    </button>
                                    )}

                                    {showButtons.delete && (
                                    <button
                                        type="button"
                                        className="btn btn-ghost btn-sm text-error px-1"
                                        title="Видалити"
                                        onClick={() => onDelete?.(row[0])}
                                    >
                                        <IconTrash size={18} stroke={1.8} />
                                    </button>
                                    )}
                                </div>
                            </td>
                        </tr>
                    ))
                )}
            </tbody>
        </table>
    </>
        
    );
}