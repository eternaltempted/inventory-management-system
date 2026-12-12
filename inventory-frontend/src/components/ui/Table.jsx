import {
    IconPencil,
    IconTrash,
    IconEye
} from "@tabler/icons-react";

export default function Table({
    cols = [],
    rows = [],
    onView,
    onEdit,
    onDelete
}) {
    return (
        <table className="table">
            <thead>
                <tr>
                    {cols.map((col, index) => (
                        <th key={index}>{col}</th>
                    ))}
                    <th className="text-center">Дії</th>
                </tr>
            </thead>

            <tbody>
                {rows.map((row, rowIndex) => (
                    <tr key={rowIndex}>
                        {row.map((cell, cellIndex) => (
                            <td key={cellIndex}>
                                {cell ?? "-"}
                            </td>
                        ))}

                        <td>
                            <div className="flex justify-end gap-0.5">
                                {/* Перегляд */}
                                <button
                                    type="button"
                                    className="btn btn-ghost btn-sm px-1"
                                    title="Переглянути"
                                    onClick={() => onView?.(row[0])}
                                >
                                    <IconEye size={18} stroke={1.8} />
                                </button>

                                {/* Редагування */}
                                <button
                                    type="button"
                                    className="btn btn-ghost btn-sm px-1"
                                    title="Редагувати"
                                    onClick={() => onEdit?.(row[0])}
                                >
                                    <IconPencil size={18} stroke={1.8} />
                                </button>

                                {/* Видалення */}
                                <button
                                    type="button"
                                    className="btn btn-ghost btn-sm text-error px-1"
                                    title="Видалити"
                                    onClick={() => onDelete?.(row[0])}
                                >
                                    <IconTrash size={18} stroke={1.8} />
                                </button>
                            </div>
                        </td>
                    </tr>
                ))}
            </tbody>
        </table>
    );
}